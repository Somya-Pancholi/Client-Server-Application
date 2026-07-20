import unittest

import main


class SocketServerTests(unittest.TestCase):
    def test_get_questions_returns_question_payload(self):
        response = main.process_request({"action": "get_questions"})
        self.assertEqual(response["status"], "ok")
        self.assertIn("data", response)
        self.assertTrue(response["data"])

    def test_submit_answers_returns_score_summary(self):
        response = main.process_request({
            "action": "submit",
            "answers": [
                {"question_id": 1, "selected_option": 0},
                {"question_id": 2, "selected_option": 1},
            ],
        })
        self.assertEqual(response["status"], "ok")
        self.assertEqual(response["score"], 2)
        self.assertEqual(response["total"], 5)
        self.assertEqual(response["percentage"], 40)


if __name__ == "__main__":
    unittest.main()
