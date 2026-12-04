import unittest
from unittest import TestCase

from day4 import instruction_reprint_cost

class Day4Test(TestCase):
    def test_instruction_reprint_cost(self):
        self.assertEqual(3, instruction_reprint_cost('rgbrgbrgbr'))
        self.assertEqual(2, instruction_reprint_cost('?rv'))
        self.assertEqual(5, instruction_reprint_cost('o??v???y'))
        self.assertEqual(4, instruction_reprint_cost('??bg?v??'))
        self.assertEqual(1, instruction_reprint_cost('??b?????'))
        self.assertEqual(1, instruction_reprint_cost('???'))

if __name__=="__main__":
    unittest.main()
