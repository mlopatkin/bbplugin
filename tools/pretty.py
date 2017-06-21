import json
import sys

line = unicode(sys.stdin.read(), encoding="utf-8")
s = json.loads(line)
line = json.dumps(s, indent=2,ensure_ascii=False)
print line.encode("utf-8")