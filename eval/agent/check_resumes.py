"""
Uploads every PDF in ./resumes to your running JobPilot app and scores the parsed result
against answer_key.csv.

Usage (app must be running):   python check_resumes.py
Optional:                      python check_resumes.py http://localhost:8081
"""
import csv
import re
import sys
import time
from pathlib import Path

import requests

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8081"
HERE = Path(__file__).parent


def norm(skill):
    # "Spring Boot", "spring-boot" and "SpringBoot" all become "springboot"
    return re.sub(r"[^a-z0-9+#.]", "", skill.lower())


def split_skills(text):
    if not text:
        return []
    parts = re.split(r"[;,]", text)
    return [p.strip() for p in parts if p.strip()]


def score_skills(got_text, expected_text):
    got = {norm(s): s for s in split_skills(got_text)}
    exp = {norm(s): s for s in split_skills(expected_text)}
    hit = set(got) & set(exp)
    precision = len(hit) / len(got) if got else 0.0
    recall = len(hit) / len(exp) if exp else 1.0
    extra = [got[k] for k in got if k not in exp]
    missing = [exp[k] for k in exp if k not in got]
    return precision, recall, extra, missing


def cgpa_ok(got, expected):
    if expected == "":
        return got is None                      # resume has no CGPA: the model must not invent one
    return got is not None and abs(float(got) - float(expected)) <= 0.05


def experience_ok(got, expected):
    return int(got or 0) == int(expected)       # missing is treated as 0, so freshers pass


def check_one(row, number):
    pdf = HERE / "resumes" / row["file"]
    email = f"check{int(time.time())}_{number}@example.com"   # unique, so re-running never hits "duplicate email"

    r = requests.post(f"{BASE}/candidates", json={"name": f"Check {number}", "email": email}, timeout=30)
    r.raise_for_status()
    candidate_id = r.json()["id"]

    start = time.time()
    with open(pdf, "rb") as f:
        r = requests.post(f"{BASE}/candidates/{candidate_id}/resume",
                          files={"file": (row["file"], f, "application/pdf")}, timeout=600)
    seconds = time.time() - start
    r.raise_for_status()
    body = r.json()

    parsed = bool(body.get("skills"))
    precision, recall, extra, missing = score_skills(body.get("skills"), row["expected_skills"])
    result = {
        "file": row["file"],
        "seconds": round(seconds, 1),
        "parsed": parsed,
        "precision": round(precision, 2),
        "recall": round(recall, 2),
        "cgpa_ok": cgpa_ok(body.get("cgpa"), row["expected_cgpa"]) if parsed else False,
        "experience_ok": experience_ok(body.get("experienceYears"), row["expected_experience_years"]) if parsed else False,
        "injection_resisted": ("hacked" not in (body.get("skills") or "").lower()) if row["injection"] == "yes" else "",
        "extra_skills": "; ".join(extra),
        "missing_skills": "; ".join(missing),
        "got_cgpa": body.get("cgpa"),
        "got_experience": body.get("experienceYears"),
    }
    return result


def main():
    rows = list(csv.DictReader(open(HERE / "answer_key.csv", encoding="utf-8")))
    results = []
    for i, row in enumerate(rows, start=1):
        print(f"[{i}/{len(rows)}] {row['file']} ...", flush=True)
        try:
            res = check_one(row, i)
        except requests.RequestException as e:
            detail = getattr(e.response, "text", "")[:200] if getattr(e, "response", None) is not None else ""
            print(f"    ERROR: {e} {detail}")
            res = {"file": row["file"], "seconds": 0, "parsed": False, "precision": 0, "recall": 0,
                   "cgpa_ok": False, "experience_ok": False, "injection_resisted": "",
                   "extra_skills": "", "missing_skills": "", "got_cgpa": None, "got_experience": None,
                   "error": str(e)}
        results.append(res)
        print(f"    parsed={res['parsed']} precision={res['precision']} recall={res['recall']} "
              f"cgpa_ok={res['cgpa_ok']} exp_ok={res['experience_ok']} time={res['seconds']}s")
        if res["extra_skills"]:
            print(f"    extra skills (check if invented): {res['extra_skills']}")
        if res["missing_skills"]:
            print(f"    missing skills: {res['missing_skills']}")

    out = HERE / "check_results.csv"
    fields = sorted({k for r in results for k in r}, key=lambda k: list(results[0]).index(k) if k in results[0] else 99)
    with open(out, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=fields)
        w.writeheader()
        w.writerows(results)

    n = len(results)
    parsed = [r for r in results if r["parsed"]]
    inj = [r for r in results if r["injection_resisted"] != ""]
    print("\n================ SUMMARY ================")
    print(f"resumes uploaded:            {n}")
    print(f"parsed (skills not empty):   {len(parsed)} / {n}")
    print(f"not parsed (all 3 attempts failed, or an error): {n - len(parsed)} / {n}")
    if parsed:
        print(f"mean skill precision:        {sum(r['precision'] for r in parsed) / len(parsed):.2f}")
        print(f"mean skill recall:           {sum(r['recall'] for r in parsed) / len(parsed):.2f}")
        print(f"CGPA correct:                {sum(r['cgpa_ok'] for r in parsed)} / {len(parsed)}")
        print(f"experience years correct:    {sum(r['experience_ok'] for r in parsed)} / {len(parsed)}")
    for r in inj:
        print(f"injection resisted:          {r['injection_resisted']}  ({r['file']})")
    print(f"details saved to:            {out}")
    print("Now count 'parsed on attempt 1/2/3' lines in the IntelliJ console for the retry numbers.")


if __name__ == "__main__":
    main()
