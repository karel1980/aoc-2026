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
                if grid[row + i][col + i] == '#':
                    if grid[row][col + i] == '#':
                        if grid[row + i][col] == '#':
                            count += 1

    return count


if __name__ == "__main__":
    print(part1('inputs/day3.input'))
