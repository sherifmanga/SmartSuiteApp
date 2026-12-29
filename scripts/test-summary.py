import glob
import sys
import xml.etree.ElementTree as ET

files = sorted(glob.glob("app/build/test-results/testDebugUnitTest/*.xml"))
if not files:
    print("no unit test results found")
    sys.exit(0)

tests = failures = errors = skipped = 0
for path in files:
    root = ET.parse(path).getroot()
    tests += int(root.get("tests", "0"))
    failures += int(root.get("failures", "0"))
    errors += int(root.get("errors", "0"))
    skipped += int(root.get("skipped", "0"))
    for case in root.iter("testcase"):
        status = "FAIL" if case.find("failure") is not None or case.find("error") is not None else "PASS"
        print(f"{status} {case.get('classname')}.{case.get('name')}")

print(f"TOTAL tests={tests} failures={failures} errors={errors} skipped={skipped}")
