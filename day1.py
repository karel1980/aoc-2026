from collections import Counter
from functools import reduce


def read_input(input_path):
    with open(input_path) as f:
        return [int(l.strip()) for l in f.readlines()]

def part1(input_path):
    numbers = read_input(input_path)

    c = Counter(numbers)

    top_3 = map(lambda kv: kv[0], c.most_common(3))
    return reduce(lambda a,b: a * b, top_3)

def part2(input_path):
    numbers = read_input(input_path)

    c = Counter([n for n in numbers])
    numbers_by_occurrence = [x[0] for x in c.most_common()]

    bottom_3 = numbers_by_occurrence[-3:]
    return reduce(lambda a,b: a * b, bottom_3)

if __name__ == "__main__":
    print("part 1:")
    print(part1('inputs/day1.input'))

    print("part 2:")
    print(part2('inputs/day1.input'))
