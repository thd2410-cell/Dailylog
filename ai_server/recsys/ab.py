from __future__ import annotations
import hashlib
from typing import Literal

Variant = Literal["A","B"]

def assign_variant(user_key: str, ratio_b: float = 0.5) -> Variant:
    """Deterministic user-level split. ratio_b=0.5 means half to B."""
    if not user_key:
        return "A"
    h = hashlib.sha256(user_key.encode("utf-8")).hexdigest()
    # map first 8 hex chars to [0,1)
    v = int(h[:8], 16) / 0xFFFFFFFF
    return "B" if v < ratio_b else "A"
