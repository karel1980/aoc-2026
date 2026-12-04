from collections import Counter

def read_input(input_file='day4.input'):
    with open(input_file, 'r') as day4:
        lines = [l.strip() for l in day4.readlines()]
        return lines


def part1(input_file='day4.input'):
    lines = read_input(input_file)

    cost = 0
    for line in lines:
        cost = cost + instruction_reprint_cost(line)

    return cost

def instruction_reprint_cost(line):
    b = find_cheapest_barcode(line)
    #print(f"cheapest for {line}: {b}")
    return barcode_cost(find_cheapest_barcode(line))

def find_cheapest_barcode(line):
    chars = list(line)
    counter = Counter(line)

    for barcode_length in range(1, len(line) + 1): 
        #print(f"trying length {barcode_length} for {line}")
        barcode = find_barcode(barcode_length, line)
        if barcode != None:
            return barcode

    raise Exception("should not happen")

def barcode_cost(barcode):
    return len(barcode)

def find_barcode(barcode_length, line):
    barcode = ['?'] * barcode_length

    for i,c in enumerate(line):
        #print(f"{line}: {i} {c} {barcode}")
        if c == '?':
            continue

        barcode_pos = i%barcode_length
        if barcode[barcode_pos] == '?':
            barcode[barcode_pos] = c
        elif barcode[barcode_pos] == c:
            continue
        else:
            #print("conflict")
            return None # conflict in characters

    #print(f"barcode for {line}: {barcode}")      
    return barcode

def part2(input_file='day4.input'):
    lines = read_input(input_file)
    barcode = "".join(lines)

    return instruction_reprint_cost(barcode)

if __name__ == "__main__":
    print("part 1:")
    print(part1('inputs/day4.input'))

    print("part 2:")
    print(part2('inputs/day4.input'))
