"""Socket-based backend for the MCQ exam system.

The Android client sends newline-delimited JSON over TCP to port 5000.
This server reads the payload, evaluates the submitted answers, and returns
another newline-delimited JSON response.
"""
import json
import os
import socket
from typing import Any, Dict, List

from fastapi import FastAPI
from pydantic import BaseModel

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
QUESTIONS_PATH = os.path.join(BASE_DIR, "questions.json")


class QuestionOut(BaseModel):
    id: int
    question: str
    options: List[str]


class AnswerItem(BaseModel):
    question_id: int
    selected_option: int


class SubmitRequest(BaseModel):
    answers: List[AnswerItem]


class SubmitResponse(BaseModel):
    status: str
    score: int
    total: int
    percentage: int


def load_questions() -> List[Dict[str, Any]]:
    with open(QUESTIONS_PATH, "r", encoding="utf-8") as fh:
        return json.load(fh)


def evaluate_answers(payload: Dict[str, Any]) -> Dict[str, Any]:
    answers = payload.get("answers", [])
    questions = load_questions()
    question_map = {q["id"]: q for q in questions}
    score = 0

    for answer in answers:
        if not isinstance(answer, dict):
            continue
        question_id = answer.get("question_id")
        selected_option = answer.get("selected_option")
        question = question_map.get(question_id)
        if question and selected_option == question.get("correct_option"):
            score += 1

    total = len(questions)
    percentage = int((score / total) * 100) if total > 0 else 0
    return {"status": "ok", "score": score, "total": total, "percentage": percentage}


def get_questions_payload() -> Dict[str, Any]:
    data = load_questions()
    clean_questions = []
    for question in data:
        clean_questions.append({
            "id": question.get("id"),
            "question": question.get("question"),
            "options": question.get("options", [])
        })
    return {"status": "ok", "data": clean_questions}


def handle_client(connection: socket.socket) -> None:
    with connection:
        data = b""
        while True:
            chunk = connection.recv(4096)
            if not chunk:
                break
            data += chunk
            if b"\n" in data:
                break

        if not data:
            response = {"status": "error", "message": "No data received"}
            connection.sendall((json.dumps(response) + "\n").encode("utf-8"))
            return

        try:
            payload = json.loads(data.decode("utf-8").strip())
        except json.JSONDecodeError as exc:
            response = {"status": "error", "message": f"Invalid JSON: {exc}"}
            connection.sendall((json.dumps(response) + "\n").encode("utf-8"))
            return

        print(f"Received payload: {payload}")
        action = payload.get("action") or payload.get("command") or payload.get("type")
        if action == "get_questions":
            response = get_questions_payload()
        elif action == "submit":
            response = evaluate_answers(payload)
        else:
            response = {"status": "error", "message": "Unsupported action"}

        connection.sendall((json.dumps(response) + "\n").encode("utf-8"))


app = FastAPI()


@app.get("/questions", response_model=List[QuestionOut])
def get_questions() -> List[Dict[str, Any]]:
    data = load_questions()
    return [
        {"id": q["id"], "question": q["question"], "options": q["options"]}
        for q in data
    ]


@app.post("/submit", response_model=SubmitResponse)
def submit_answers(payload: SubmitRequest) -> SubmitResponse:
    data = load_questions()
    question_map = {q["id"]: q for q in data}
    score = 0

    for ans in payload.answers:
        question = question_map.get(ans.question_id)
        if question and ans.selected_option == question.get("correct_option"):
            score += 1

    total = len(data)
    percentage = int((score / total) * 100) if total > 0 else 0
    return SubmitResponse(status="ok", score=score, total=total, percentage=percentage)


def start_server(host: str = "0.0.0.0", port: int = 5000) -> None:
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind((host, port))
    server.listen(5)
    print(f"Socket server listening on {host}:{port}")

    try:
        while True:
            connection, address = server.accept()
            print(f"Accepted connection from {address}")
            handle_client(connection)
    except KeyboardInterrupt:
        print("Server stopped")
    finally:
        server.close()


if __name__ == "__main__":
    start_server()
