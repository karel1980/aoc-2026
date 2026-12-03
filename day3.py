
def read_grid(input_file = 'day3.input'):
    with open(input_file, 'r') as day3:
        lines = day3.readlines()
        print(lines)
        return lines

def part1():
    grid = read_grid()

    count = 0

    height = len(grid)
    width = len(grid[0])

    for row in range(height):
        for col in range(width):
            if grid[row][col] == '.':
                continue

            available = min(height - row, width - col)
            for i in range(1, available):
                if grid[row+i][col+1] == '#':





    return count

if __name__=="__main__":
    part1()