from typing import Any


def read_grid(input_file='day3.input'):
    with open(input_file, 'r') as day3:
        lines = [l.strip() for l in day3.readlines()]
        return lines


def part1(input_file='day3.input'):
    grid = read_grid(input_file)

    count = 0

    height = len(grid)
    width = len(grid[0])

    for row in range(height):
        for col in range(width):
            if grid[row][col] == '.':
                continue

            available = min(height - row, width - col)
            for i in range(1, available):
                if has_square(grid, row, col, i):
                    count += 1

    return count


def has_square(grid: list[str], row: int, col: int, square_size: int) -> int:
    if grid[row + square_size][col + square_size] == '#':
        if grid[row][col + square_size] == '#':
            if grid[row + square_size][col] == '#':
                return True
    return False


def part2(input_file='day3.input'):
    grid = read_grid(input_file)

    height = len(grid)
    width = len(grid[0])

    coords = grid_to_coords(grid, height, width)

    count = 0
    for point1 in coords:
        for point2 in coords:
            if point1 == point2:
                continue
            row1, col1 = point1
            row2, col2 = point2

            dy = row2 - row1
            dx = col2 - col1
            valid_pair = dy >= 0 and dx > 0

            if not valid_pair: continue

            point3 = (row1 + dx + dy, col1 + dx - dy)
            point4 = (row1 + dx, col1 - dy)

            if point3 in coords and point4 in coords:
                # print("quad found: ", point1, point2, point3, point4)
                # print("dy, dx: ", dy, dx)
                # print_points([point1, point2, point3, point4], height, width)
                count += 1

    return count


def grid_to_coords(grid: list[str], height: int, width: int) -> list[Any]:
    coords = []
    for row in range(height):
        for col in range(width):
            if grid[row][col] == '#':
                coords.append((row, col))
    return coords


def print_points(points, height, width):
    rows = []
    for y in range(height):
        rows.append(["."] * width)

    for p in points:
        rows[p[0]][p[1]] = "#"

    for row in rows:
        print("".join(row))

if __name__ == "__main__":
    print("part 1:")
    print(part1('inputs/day3.input'))

    print("part 2:")
    print(part2('inputs/day3.input'))
