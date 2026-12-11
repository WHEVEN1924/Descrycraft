"""Check the 26.3 recipe, item-display and workbench mining resources."""

import json
from pathlib import Path
import re


ROOT = Path(__file__).resolve().parents[1]
RESOURCES = ROOT / "src/main/resources"
ASSETS = RESOURCES / "assets/descrycraft"


def main():
    registry = (ROOT / "src/main/java/dev/descrycraft/descrycraft/registry/ModItems.java").read_text(
        encoding="utf-8"
    )
    items = set(re.findall(r'ITEMS\.register\w*\("([a-z0-9_]+)"', registry))
    assert items, "No registered items found"
    for name in sorted(items):
        definition = json.loads((ASSETS / "items" / f"{name}.json").read_text())
        assert definition["model"]["type"] == "minecraft:model", name
        model = definition["model"]["model"]
        assert model == f"descrycraft:item/{name}", name
        assert (ASSETS / "models/item" / f"{name}.json").is_file(), name

    recipes = list((RESOURCES / "data/descrycraft/recipe").glob("*.json"))
    for path in recipes:
        recipe = json.loads(path.read_text())
        assert recipe["type"] == "minecraft:crafting_shaped", path
        assert recipe["key"], path
        for ingredient in recipe["key"].values():
            assert isinstance(ingredient, str), f"{path.name} uses a legacy ingredient"
            assert ":" in ingredient, path
            if ingredient.startswith("descrycraft:"):
                assert ingredient.removeprefix("descrycraft:") in items, path
        symbols = set("".join(recipe["pattern"])) - {" "}
        assert symbols == set(recipe["key"]), path
        assert recipe["result"]["id"].removeprefix("descrycraft:") in items, path

    tag = json.loads(
        (RESOURCES / "data/minecraft/tags/block/mineable/pickaxe.json").read_text()
    )
    assert not tag.get("replace", False), "Mining tag must preserve other blocks"
    assert "descrycraft:module_workbench" in tag["values"]
    print(f"Verified {len(items)} item definitions, {len(recipes)} recipes and the workbench mining tag")


if __name__ == "__main__":
    main()
