def read_input(input_path):
    with open(input_path) as f:
        return [l.strip() for l in f.readlines()][0]

def part1(input_path):
    line = read_input(input_path)
    # print(line)
    return 0

def part2(input_path):
    return 0

if __name__ == "__main__":
    print("part 1:")
    print(part1('inputs/day2.input'))

    print("part 2:")
    print(part2('inputs/day2.input'))
