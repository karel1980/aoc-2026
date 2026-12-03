import unittest
from unittest import TestCase

from day3 import read_grid, part1


class TestDay3(TestCase):
    def test_read_grid(self):
        grid = read_grid('day3.example.input')

        assert grid[0][0] == '#'

    def test_part1(self):
        solution = part1('day3.example.input')

        assert solution == 1

if __name__=="__main__":
    unittest.main()
