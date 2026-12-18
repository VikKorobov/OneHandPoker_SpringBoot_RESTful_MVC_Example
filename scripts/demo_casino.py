"""Play a live One-Hand Poker demo until the house gains another profit target.

The mock user service accepts even player IDs and rejects odd ones.
This script uses even IDs as the demo players, places valid bets,
and keeps playing until the casino stats show the requested gain
from the house profit already stored when the run starts.
"""

from __future__ import annotations

import argparse
import http.client
import json
import os
import random
import re
import sys
import threading
import time
from collections import Counter, deque
from concurrent.futures import ThreadPoolExecutor, as_completed
from decimal import Decimal
from urllib.parse import urlparse


API_PREFIX = "/casino/onehandpoker/api"
BETS = [25, 50, 75, 100, 150, 200, 500, 1000]
BET_WEIGHTS = [8, 7, 6, 5, 4, 3, 2, 1]
DEFAULT_HOUSE_GAIN = Decimal("1000000")
NOTABLE_WIN = Decimal("10000")
PLAYER_RANGE_WIDTH = 1000
PLAYER_RANGE_SHIFT_EVERY = 10000
PLAYER_RANGE_SHIFT_MIN = 100
PLAYER_RANGE_SHIFT_MAX = 301
LIVE_RANKING_SIZE = 10
ANSI_PATTERN = re.compile(r"\033\[[0-9;]*m")
RANKING_COLUMN_WIDTH = 36

_thread_state = threading.local()


def enable_console_color() -> None:

    if os.name != "nt":
        return

    try:
        import ctypes

        kernel32 = ctypes.windll.kernel32
        handle = kernel32.GetStdHandle(-11)
        mode = ctypes.c_uint()
        if kernel32.GetConsoleMode(handle, ctypes.byref(mode)):
            kernel32.SetConsoleMode(handle, mode.value | 0x0004)
    except Exception:
        return


def color(text: str, code: str) -> str:

    if not sys.stdout.isatty():
        return text

    return f"\033[{code}m{text}\033[0m"


def visible_length(text: str) -> int:

    return len(ANSI_PATTERN.sub("", text))


def pad_visible(text: str, width: int) -> str:

    return text + " " * max(0, width - visible_length(text))


def connection_for(base_url: str) -> http.client.HTTPConnection:

    connection = getattr(_thread_state, "connection", None)

    if connection is None:
        parsed = urlparse(base_url)
        connection = http.client.HTTPConnection(parsed.hostname, parsed.port or 80, timeout=30)
        _thread_state.connection = connection

    return connection


def close_connection() -> None:

    connection = getattr(_thread_state, "connection", None)

    if connection is not None:
        connection.close()
        _thread_state.connection = None


def request(method: str, url: str, payload: dict | None = None, accept: str = "application/json") -> tuple[int, str]:

    parsed = urlparse(url)
    path = parsed.path
    data = None
    headers = {"Accept": accept, "Connection": "keep-alive"}

    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers["Content-Type"] = "application/json"

    last_error: Exception | None = None

    for _ in range(2):
        connection = connection_for(url)

        try:
            connection.request(method, path, body=data, headers=headers)
            response = connection.getresponse()
            return response.status, response.read().decode("utf-8")
        except (http.client.HTTPException, OSError) as error:
            last_error = error
            close_connection()

    raise RuntimeError(f"Could not reach {url}: {last_error}")


def request_json(method: str, url: str, payload: dict | None = None) -> tuple[int, object]:

    status, body = request(method, url, payload)

    try:
        parsed_body = json.loads(body) if body else None
    except json.JSONDecodeError as error:
        raise RuntimeError(f"Could not read JSON from {url}: {error}") from error

    return status, parsed_body


class PlayerRange:

    def __init__(self, rng: random.Random) -> None:

        self.rng = rng
        self.start = rng.randint(1, 1_000_000)
        self.end = self.start + PLAYER_RANGE_WIDTH
        self.next_shift_at = PLAYER_RANGE_SHIFT_EVERY
        self.lock = threading.Lock()

    def player_id(self, rng: random.Random) -> int:

        with self.lock:
            return 2 * rng.randint(self.start, self.end)

    def bounds(self) -> tuple[int, int]:

        with self.lock:
            return 2 * self.start, 2 * self.end

    def after_game(self, played: int) -> None:

        with self.lock:
            while played >= self.next_shift_at:
                self.shift()
                self.next_shift_at += PLAYER_RANGE_SHIFT_EVERY

    def shift(self) -> None:

        step = self.rng.randint(PLAYER_RANGE_SHIFT_MIN, PLAYER_RANGE_SHIFT_MAX)

        if self.rng.random() < 0.5:
            step = -step

        new_start = self.start + step

        if new_start < 1:
            new_start = self.start + abs(step)

        self.start = new_start
        self.end = self.start + PLAYER_RANGE_WIDTH


def play_game(base_url: str, player_id: int, player_bet: int) -> dict:

    status, body = request_json(
        "POST",
        f"{base_url}{API_PREFIX}/play",
        {"playerId": player_id, "playerBet": player_bet},
    )

    if status != 200 or not isinstance(body, dict):
        raise RuntimeError(f"Play failed for player {player_id}: HTTP {status} {body}")

    body["playerId"] = player_id
    return body


def money(value: object) -> Decimal:

    return Decimal(str(value))


def format_money(value: Decimal) -> str:

    return f"{value:,.2f}"


def format_rank(rank: object) -> str:

    return str(rank).replace("_", " ")


def fetch_stats(base_url: str) -> dict:

    status, stats = request_json("GET", f"{base_url}{API_PREFIX}/games/stats")

    if status != 200 or not isinstance(stats, dict):
        raise RuntimeError(f"Could not read casino stats: HTTP {status} {stats}")

    return stats


def house_profit(stats: dict) -> Decimal:

    return money(stats.get("totalProfit", 0))


def format_player_row(player_id: int, game_count: int, profit: Decimal) -> str:

    profit_text = format_money(profit)
    return (
        f"  player {player_id:<7}  "
        f"{game_count:>4} games  "
        f"net {color(profit_text, '32' if profit >= 0 else '31')}"
    )


def format_ranking_cell(row: tuple[int, int, Decimal] | None) -> str:

    if row is None:
        return ""

    player_id, game_count, profit = row
    profit_text = format_money(profit)
    return (
        f"player {player_id:<7} {game_count:>3}g  "
        f"{color(f'{profit_text:>11}', '32' if profit >= 0 else '31')}"
    )


def print_player_rows(rows: list[tuple[int, int, Decimal]]) -> None:

    for player_id, game_count, profit in rows:
        print(format_player_row(player_id, game_count, profit))


def print_stats(title: str, stats: dict) -> None:

    house = house_profit(stats)
    house_text = format_money(house)

    print(f"\n{color(title, '1;36')}")
    print(f"  games:        {stats.get('gameCount')}")
    if "playerCount" in stats:
        print(f"  players:      {stats.get('playerCount')}")
    print(f"  wins:         {stats.get('winCount')}")
    print(f"  losses:       {stats.get('lossCount')}")
    print(f"  break-even:   {stats.get('breakEvenCount')}")
    print(f"  gross profit: {stats.get('grossProfit')}")
    print(f"  gross loss:   {stats.get('grossLoss')}")
    print(f"  total profit: {color(house_text, '32' if house >= 0 else '31')}")


class DemoBoard:

    def __init__(
        self,
        base_url: str,
        starting_profit: Decimal,
        house_gain: Decimal,
        player_range: PlayerRange,
        workers: int,
    ) -> None:

        self.base_url = base_url
        self.starting_profit = starting_profit
        self.house_gain = house_gain
        self.house_target = starting_profit + house_gain
        self.player_range = player_range
        self.workers = workers
        self.started_at = time.perf_counter()
        self.played = 0
        self.stats: dict = {}
        self.ranks: Counter[str] = Counter()
        self.recent: deque[str] = deque(maxlen=6)
        self.notable: deque[str] = deque(maxlen=5)
        self.best_win = Decimal("0")
        self.best_line = "none yet"
        self.player_games: Counter[int] = Counter()
        self.player_profit: dict[int, Decimal] = {}
        self.lock = threading.Lock()
        self.drawn_lines = 0
        self.live_screen = False
        self.stop_display = threading.Event()
        self.display_thread = threading.Thread(target=self.refresh, daemon=True)

    def record(self, game: dict) -> None:

        net = money(game.get("playerNetProfit", 0))
        bet = money(game.get("playerBet", 0))
        payout = money(game.get("playerPayout", 0))
        rank = str(game.get("handRank", "UNKNOWN"))
        player_id = game.get("playerId")
        game_id = game.get("gameId")

        if net > 0:
            outcome = color(f"WIN  {format_money(net):>10}", "32")
        elif net < 0:
            outcome = color(f"LOSS {format_money(net):>10}", "31")
        else:
            outcome = color(f"PUSH {format_money(net):>10}", "33")

        line = (
            f"  #{game_id:<6} player {player_id:<3}  bet {format_money(bet):>8}  "
            f"{format_rank(rank):<16}  {outcome}"
        )

        with self.lock:
            self.played += 1
            self.ranks[rank] += 1
            self.recent.append(line)

            if net > NOTABLE_WIN:
                self.notable.append(color("★ " + line.strip(), "1;33"))

            if net > self.best_win:
                self.best_win = net
                self.best_line = f"player {player_id}  {format_rank(rank)}  +{format_money(net)}"

            self.player_games[player_id] += 1
            self.player_profit[player_id] = self.player_profit.get(player_id, Decimal("0")) + net

    def update_stats(self) -> dict:

        stats = fetch_stats(self.base_url)

        with self.lock:
            self.stats = stats

        return stats

    def house_profit(self) -> Decimal:

        with self.lock:
            stats = dict(self.stats)

        if not stats:
            return Decimal("0")

        return house_profit(stats)

    def reached_target(self) -> bool:

        return self.house_profit() >= self.house_target

    def start(self) -> None:

        if sys.stdout.isatty():
            sys.stdout.write("\033[?1049h\033[?25l\033[H")
            sys.stdout.flush()
            self.live_screen = True

        self.display_thread.start()

    def finish(self) -> None:

        self.stop_display.set()
        self.display_thread.join()

        if self.live_screen:
            sys.stdout.write("\033[?25h\033[?1049l")
            sys.stdout.flush()
            self.live_screen = False
            self.drawn_lines = 0
            return

        self.draw()

    def refresh(self) -> None:

        last_stats_at = 0.0

        while not self.stop_display.wait(0.2):
            now = time.perf_counter()

            if now - last_stats_at >= 1.0:
                try:
                    self.update_stats()
                except RuntimeError:
                    pass
                last_stats_at = now

            self.draw()

    def standings(self) -> list[tuple[int, int, Decimal]]:

        with self.lock:
            rows = [
                (player_id, self.player_games[player_id], self.player_profit[player_id])
                for player_id in self.player_games
            ]

        rows.sort(key=lambda item: item[2], reverse=True)
        return rows

    def snapshot(self) -> dict:

        with self.lock:
            standings = [
                (player_id, self.player_games[player_id], self.player_profit[player_id])
                for player_id in self.player_games
            ]
            state = {
                "played": self.played,
                "stats": dict(self.stats),
                "best_line": self.best_line,
                "notable": list(self.notable),
                "recent": list(self.recent),
                "ranks": self.ranks.most_common(4),
                "standings": standings,
            }

        state["standings"].sort(key=lambda item: item[2], reverse=True)
        return state

    def draw(self) -> None:

        state = self.snapshot()
        played = state["played"]
        stats = state["stats"]
        house = house_profit(stats) if stats else self.starting_profit
        gain = house - self.starting_profit
        elapsed = max(time.perf_counter() - self.started_at, 0.001)
        rate = played / elapsed
        visible_gain = gain if gain > 0 else Decimal("0")
        ratio = min(float(visible_gain / self.house_gain), 1.0) if self.house_gain else 1.0
        filled = int(ratio * 28)
        bar = "█" * filled + "░" * (28 - filled)
        house_text = format_money(house)
        house_colored = color(house_text, "32" if house >= 0 else "31")
        gain_text = format_money(gain)
        gain_colored = color(gain_text, "32" if gain >= 0 else "31")
        casino_games = stats.get("gameCount", 0)
        player_low, player_high = self.player_range.bounds()

        lines = [
            color("ONE-HAND POKER", "1;36")
            + f"   players {player_low}..{player_high}   {self.workers} workers",
            (
                f"[{bar}]  gain {gain_colored} / {format_money(self.house_gain)}   "
                f"{ratio * 100:5.1f}%   house {house_colored}   "
                f"{played} games this run   {rate:6.1f} games/s"
            ),
            (
                f"casino games {casino_games}   "
                f"wins {stats.get('winCount', 0)}   "
                f"losses {stats.get('lossCount', 0)}   "
                f"break-even {stats.get('breakEvenCount', 0)}   "
                f"total profit {stats.get('totalProfit', 0)}"
            ),
            f"best win so far: {state['best_line']}",
            "notable hands",
        ]

        notable_lines = state["notable"]
        while len(notable_lines) < 5:
            notable_lines.append("  none yet" if not state["notable"] and not notable_lines else "")
        lines.extend(notable_lines)
        lines.append("latest hands")
        recent_lines = state["recent"]
        while len(recent_lines) < 6:
            recent_lines.append("")
        lines.extend(recent_lines)

        common = ", ".join(
            f"{format_rank(rank)} {count}"
            for rank, count in state["ranks"]
        ) or "none yet"
        lines.append(f"seen most: {common}")

        standings = state["standings"]
        top_rows = standings[:LIVE_RANKING_SIZE]
        worst_rows = list(reversed(standings))[:LIVE_RANKING_SIZE]
        column_width = max(RANKING_COLUMN_WIDTH, visible_length("top players") + 2)
        lines.append(pad_visible("top players", column_width) + "worst players")

        for index in range(LIVE_RANKING_SIZE):
            left = format_ranking_cell(top_rows[index] if index < len(top_rows) else None)
            right = format_ranking_cell(worst_rows[index] if index < len(worst_rows) else None)

            if not standings and index == 0:
                left = "none yet"
                right = "none yet"

            lines.append(pad_visible(left, column_width) + right)

        if self.live_screen:
            sys.stdout.write("\033[H")
        elif sys.stdout.isatty() and self.drawn_lines:
            sys.stdout.write(f"\033[{self.drawn_lines}A")

        for line in lines:
            sys.stdout.write("\033[2K" + line + "\n")

        if self.live_screen:
            sys.stdout.write("\033[J")

        sys.stdout.flush()
        self.drawn_lines = len(lines)


def parse_args() -> argparse.Namespace:

    parser = argparse.ArgumentParser(
        description="Play One-Hand Poker until the house gains another profit target from the current casino state."
    )
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--players", type=int, default=100, help="Unused. Player IDs come from a sliding even-ID range.")
    parser.add_argument(
        "--house-target",
        type=Decimal,
        default=DEFAULT_HOUSE_GAIN,
        help="Additional house profit to gain from the current casino state.",
    )
    parser.add_argument("--workers", type=int, default=96, help="Concurrent play requests.")
    parser.add_argument("--delay", type=float, default=0.0, help="Seconds to wait between games when --workers is 1.")
    parser.add_argument("--seed", type=int, default=None)
    return parser.parse_args()


def main() -> None:

    enable_console_color()
    args = parse_args()

    if args.house_target <= 0:
        raise SystemExit("--house-target must be greater than 0.")

    if args.workers < 1:
        raise SystemExit("--workers must be at least 1.")

    if args.seed is not None:
        random.seed(args.seed)

    base_url = args.base_url.rstrip("/")
    range_rng = random.Random(None if args.seed is None else args.seed + 10_000)
    player_range = PlayerRange(range_rng)
    player_low, player_high = player_range.bounds()

    try:
        stats = fetch_stats(base_url)
    except RuntimeError as error:
        raise SystemExit(str(error)) from error

    starting_profit = house_profit(stats)
    board = DemoBoard(base_url, starting_profit, args.house_target, player_range, args.workers)
    board.stats = stats
    stop_playing = threading.Event()

    print(
        f"Starting from house profit {format_money(starting_profit)} "
        f"and playing until the house gains another {format_money(args.house_target)} "
        f"with player IDs {player_low}..{player_high} "
        f"and {args.workers} workers"
    )
    print(f"Target house profit from /games/stats: {format_money(board.house_target)}")

    def run_worker(worker_index: int) -> None:

        rng = random.Random(None if args.seed is None else args.seed + worker_index)

        try:
            while not stop_playing.is_set():
                player_id = player_range.player_id(rng)
                bet = rng.choices(BETS, weights=BET_WEIGHTS, k=1)[0]
                game = play_game(base_url, player_id, bet)

                if args.delay > 0 and args.workers == 1:
                    time.sleep(args.delay)

                board.record(game)
                player_range.after_game(board.played)

                if board.reached_target():
                    stop_playing.set()
        finally:
            close_connection()

    board.start()

    try:
        while not board.reached_target():
            stop_playing.clear()

            with ThreadPoolExecutor(max_workers=args.workers) as executor:
                futures = [
                    executor.submit(run_worker, worker_index)
                    for worker_index in range(args.workers)
                ]

                for future in as_completed(futures):
                    future.result()
    except Exception as error:
        stop_playing.set()
        board.finish()
        raise SystemExit(str(error)) from error
    except KeyboardInterrupt:
        stop_playing.set()
        board.finish()
        raise

    board.finish()

    try:
        stats = board.update_stats()
    except RuntimeError as error:
        raise SystemExit(str(error)) from error

    print_stats("Casino stats from /games/stats", stats)

    standings = board.standings()

    print(f"\n{color('Player standings for this run', '1;36')}")
    print_player_rows(standings[:10])

    if len(standings) > 10:
        print(f"  ... {len(standings) - 10} more players")

    print(f"\n{color('Worst players for this run', '1;36')}")
    print_player_rows(list(reversed(standings))[:10])

    print("\nOpen the live statistics at:")
    print(f"  {base_url}{API_PREFIX}/games/stats")
    print(f"  {base_url}/swagger-ui/index.html")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        sys.exit("Demo stopped.")
