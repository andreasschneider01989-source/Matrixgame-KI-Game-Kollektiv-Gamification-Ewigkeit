"""Dependency-free reference core for the Matrixgame grid/Canvas route quest.

This module proposes an adapter boundary; it is not an authoritative game engine.
"""
from __future__ import annotations

from dataclasses import dataclass
import heapq
import math
from typing import Iterable, Mapping, Sequence


@dataclass(frozen=True)
class Edge:
    target: str
    cost: float


@dataclass(frozen=True)
class GraphView:
    nodes: tuple[str, ...]
    adjacency: Mapping[str, tuple[Edge, ...]]
    source_domain: str


@dataclass(frozen=True)
class CandidatePath:
    nodes: tuple[str, ...]
    total_cost: float
    expanded_nodes: tuple[str, ...]


def _validate_graph(graph: GraphView) -> None:
    node_set = set(graph.nodes)
    if len(node_set) != len(graph.nodes):
        raise ValueError("node IDs must be unique")
    if set(graph.adjacency) - node_set:
        raise ValueError("adjacency contains an unknown source node")
    for source, edges in graph.adjacency.items():
        for edge in edges:
            if edge.target not in node_set:
                raise ValueError(f"unknown target node: {edge.target}")
            if not math.isfinite(edge.cost) or edge.cost < 0:
                raise ValueError("edge costs must be finite and non-negative")


def shortest_path(graph: GraphView, start: str, goal: str) -> CandidatePath | None:
    """Dijkstra with stable tie-breaking; returns None if goal is unreachable."""
    _validate_graph(graph)
    if start not in graph.nodes or goal not in graph.nodes:
        raise ValueError("start and goal must exist in graph")
    queue: list[tuple[float, str]] = [(0.0, start)]
    distances = {start: 0.0}
    previous: dict[str, str] = {}
    expanded: list[str] = []
    visited: set[str] = set()

    while queue:
        distance, node = heapq.heappop(queue)
        if node in visited or distance != distances.get(node):
            continue
        visited.add(node)
        expanded.append(node)
        if node == goal:
            break
        for edge in sorted(graph.adjacency.get(node, ()), key=lambda item: (item.target, item.cost)):
            candidate = distance + edge.cost
            old = distances.get(edge.target, math.inf)
            if candidate < old:
                distances[edge.target] = candidate
                previous[edge.target] = node
                heapq.heappush(queue, (candidate, edge.target))

    if goal not in distances:
        return None
    route = [goal]
    while route[-1] != start:
        route.append(previous[route[-1]])
    route.reverse()
    return CandidatePath(tuple(route), distances[goal], tuple(expanded))


def grid_to_graph(rows: Sequence[str], entry_costs: Mapping[str, float]) -> GraphView:
    """Convert a rectangular grid to a four-neighbor directed weighted graph.

    A move pays the entry cost of its destination cell. '#' is always blocked.
    """
    if not rows or not rows[0]:
        raise ValueError("grid must not be empty")
    width = len(rows[0])
    if any(len(row) != width for row in rows):
        raise ValueError("grid must be rectangular")
    nodes: list[str] = []
    coords: dict[str, tuple[int, int]] = {}
    for y, row in enumerate(rows):
        for x, cell in enumerate(row):
            if cell == "#":
                continue
            if cell not in entry_costs:
                raise ValueError(f"missing entry cost for cell {cell!r}")
            node = f"{x},{y}"
            nodes.append(node)
            coords[node] = (x, y)
    adjacency: dict[str, tuple[Edge, ...]] = {}
    for node, (x, y) in coords.items():
        edges: list[Edge] = []
        for nx, ny in ((x, y - 1), (x - 1, y), (x + 1, y), (x, y + 1)):
            target = f"{nx},{ny}"
            if target in coords:
                cell = rows[ny][nx]
                edges.append(Edge(target, float(entry_costs[cell])))
        adjacency[node] = tuple(edges)
    return GraphView(tuple(nodes), adjacency, "grid_2d")


def canvas_to_graph(nodes: Iterable[str], edges: Iterable[Sequence[object]]) -> GraphView:
    """Project a Canvas graph export into the same read-only graph contract.

    Each edge is [source, target, cost]. Directedness is explicit; callers should
    provide the reverse edge when the source relation is undirected.
    """
    node_ids = tuple(str(node) for node in nodes)
    adjacency_lists: dict[str, list[Edge]] = {node: [] for node in node_ids}
    if len(set(node_ids)) != len(node_ids):
        raise ValueError("node IDs must be unique")
    for item in edges:
        if len(item) != 3:
            raise ValueError("each edge must contain source, target and cost")
        source, target, cost = str(item[0]), str(item[1]), float(item[2])
        if source not in adjacency_lists:
            raise ValueError(f"unknown source node: {source}")
        adjacency_lists[source].append(Edge(target, cost))
    graph = GraphView(node_ids, {key: tuple(value) for key, value in adjacency_lists.items()}, "infinity_canvas_graph")
    _validate_graph(graph)
    return graph


def evaluate_route(candidate: CandidatePath | None, expected_cost: float | None) -> dict[str, float | bool | None]:
    """Return a metric vector; hints and wrong attempts are never penalized."""
    success = candidate is not None and expected_cost is not None and math.isclose(
        candidate.total_cost, expected_cost, rel_tol=1e-9, abs_tol=1e-9
    )
    return {
        "task_success": bool(success),
        "rule_correctness": bool(success),
        "explanation_quality": None,
        "transfer_success": None,
        "calibration_error": None,
        "hint_penalty": 0,
        "incorrect_attempt_penalty": 0,
        "speed_bonus": False,
    }
