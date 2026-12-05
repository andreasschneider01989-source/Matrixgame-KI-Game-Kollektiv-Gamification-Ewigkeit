import pytest

from matrixgame_science.spatial import orthogonal_direction_count, orthogonal_neighbors_3d


def test_three_dimensional_orthogonal_direction_count_is_six():
    assert orthogonal_direction_count(3) == 6
    assert orthogonal_direction_count(2) == 4


def test_interior_point_has_six_orthogonal_neighbours_in_stable_order():
    assert orthogonal_neighbors_3d((1, 1, 1), (3, 3, 3)) == (
        (0, 1, 1), (2, 1, 1), (1, 0, 1),
        (1, 2, 1), (1, 1, 0), (1, 1, 2),
    )


def test_corner_point_has_only_three_in_bounds_neighbours():
    assert orthogonal_neighbors_3d((0, 0, 0), (3, 3, 3)) == (
        (1, 0, 0), (0, 1, 0), (0, 0, 1),
    )


def test_single_cell_grid_has_no_neighbours():
    assert orthogonal_neighbors_3d((0, 0, 0), (1, 1, 1)) == ()


@pytest.mark.parametrize("dimensions", (0, -1, True, 3.0))
def test_direction_count_rejects_invalid_dimensions(dimensions):
    with pytest.raises(ValueError):
        orthogonal_direction_count(dimensions)


def test_neighbour_function_rejects_invalid_shapes_and_points():
    with pytest.raises(ValueError):
        orthogonal_neighbors_3d((0, 0), (2, 2, 2))
    with pytest.raises(ValueError):
        orthogonal_neighbors_3d((0, 0, 0), (2, 2))
    with pytest.raises(ValueError):
        orthogonal_neighbors_3d((0, 0, 0), (2, 0, 2))
    with pytest.raises(ValueError):
        orthogonal_neighbors_3d((2, 0, 0), (2, 2, 2))
    with pytest.raises(ValueError):
        orthogonal_neighbors_3d((False, 0, 0), (2, 2, 2))
