from pydoc import source_synopsis


def read_input(input_path):
    with open(input_path) as f:
        return [l.strip() for l in f.readlines()][0]

COLORS = "roygbv"

def part1(input_path):
    instructions = read_input(input_path)

    distance = 0
    state = 0

    for instruction in instructions:
        current_color = COLORS[state]
        step_distance = calculate_step_distance(current_color, instruction)
        print(f"from {current_color} to {instruction}: {step_distance}")
        distance = distance + step_distance
        state = (state + step_distance) % len(COLORS)

    return distance

def calculate_step_distance(current_color, instruction):
    state = COLORS.index(current_color)
    instruction_index  = COLORS.index(instruction)
    if instruction_index == state:
        return 6
    if state < instruction_index:
        return instruction_index - state
    return 6 + instruction_index - state

def part2(input_path):
    return 0


if __name__ == "__main__":
    print("part 1:")
    print(part1('inputs/day2.input'))

    print("part 2:")
    print(part2('inputs/day2.input'))
