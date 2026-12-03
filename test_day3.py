import unittest
from unittest import TestCase

from day3 import read_grid, part1, part2


class TestDay3(TestCase):
    def test_read_grid(self):
        grid = read_grid('examples/day3.example.input')

        assert grid[0][0] == '#'

    def test_part1(self):
        actual = part1('examples/day3.example.input')

        self.assertEqual(actual, 1)

    def test_part2_3x3(self):
        actual = part2('examples/day3.3x3')

        self.assertEqual(actual, 6)

if __name__=="__main__":
    unittest.main()
