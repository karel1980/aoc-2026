from unittest import TestCase
from day2 import calculate_step_distance

class Day2Test(TestCase):
    def test_calculate_step_distance(self):
        self.assertEqual(6, calculate_step_distance("r", "r"))
        self.assertEqual(1, calculate_step_distance("r", "o"))
        self.assertEqual(5, calculate_step_distance("o", "r"))
