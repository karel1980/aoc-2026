import unittest
from unittest import TestCase

from day3 import read_grid, part1


class TestDay3(TestCase):
    def test_read_grid(self):
        grid = read_grid('examples/day3.example.input')

        assert grid[0][0] == '#'

    def test_part1(self):
        actual = part1('examples/day3.example.input')

        self.assertEqual(actual, 1)

if __name__=="__main__":
    unittest.main()
