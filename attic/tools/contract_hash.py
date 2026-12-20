#!/usr/bin/env python3
"""Compute the reproducible contract hash for schema/api-contract-1.7.10.json.

Canonicalization spec (exact, reproducible, independent of the stored value):
  1. Load the schema as JSON.
  2. Drop the "contract_hash" member (it must not contribute to its own hash,
     otherwise the stored value could never be verified).
  3. Serialize with json.dumps(sort_keys=True, separators=(",", ":"),
     ensure_ascii=False) — the jq -S -c equivalent (recursively sorted keys,
     no inter-token whitespace, UTF-8, no unicode-escape sequences).
  4. UTF-8 encode and append a single trailing "\\n" (jq emits a trailing
     newline; hashing the stream as-is includes it).
  5. contract_hash := "sha256:" + sha256(canonical_bytes).hexdigest()

The hash intentionally covers contract_revision and every symbol member, but
not the contract_hash field itself.

Usage:
  python3 tools/contract_hash.py [schema.json]
  # default: schema/api-contract-1.7.10.json (run from the repo root)
"""
import hashlib
import json
import sys


def canonical_bytes(obj):
    obj = {k: v for k, v in obj.items() if k != "contract_hash"}
    text = json.dumps(obj, sort_keys=True, separators=(",", ":"), ensure_ascii=False)
    return (text + "\n").encode("utf-8")


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else "schema/api-contract-1.7.10.json"
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    digest = hashlib.sha256(canonical_bytes(data)).hexdigest()
    print("sha256:" + digest)


if __name__ == "__main__":
    main()
