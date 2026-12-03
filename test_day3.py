import unittest
from unittest import TestCase

from day3 import read_grid, part1, part2


class TestDay3(TestCase):
    def test_read_grid(self):
        grid = read_grid('examples/day3.example.input')

        assert grid[0][0] == '#'

    def test_part1(self):
        actual = part1('examples/day3.example.input')

        self.assertEqual(1, actual)

    def test_part1_nested(self):
        actual = part1('examples/day3.nested')

        self.assertEqual(2, actual)

    def test_part2_3x3(self):
        actual = part2('examples/day3.3x3')

        self.assertEqual(6, actual)

    def test_part2_3x3_skewed(self):
        actual = part2('examples/day3.3x3-skewed')

        self.assertEqual(6, actual)

if __name__=="__main__":
    unittest.main()
