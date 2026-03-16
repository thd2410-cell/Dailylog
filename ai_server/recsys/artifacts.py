from __future__ import annotations
import json
import os
from typing import Dict, List, Any

ARTIFACT_DIR = os.getenv("RECSYS_ARTIFACT_DIR", os.path.join(os.path.dirname(__file__), "artifacts"))

def _load_json(name: str, default):
    path = os.path.join(ARTIFACT_DIR, name)
    if not os.path.exists(path):
        return default
    with open(path, "r", encoding="utf-8") as f:
        return json.load(f)

def load_user_topk() -> Dict[str, List[str]]:
    """Batch 산출물: user_key -> [item_id,...]"""
    return _load_json("user_topk.json", {})

def load_item_sim() -> Dict[str, List[str]]:
    """Batch 산출물: item_id -> [similar_item_id,...]"""
    return _load_json("item_sim.json", {})

def artifacts_info() -> Dict[str, Any]:
    user_topk = load_user_topk()
    item_sim  = load_item_sim()
    return {
        "artifact_dir": ARTIFACT_DIR,
        "user_topk_users": len(user_topk),
        "item_sim_items": len(item_sim),
    }
