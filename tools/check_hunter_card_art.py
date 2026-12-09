"""Audita la conexión Perfil → tarjeta de evolución y sus recursos por rango."""
from pathlib import Path
import re


def hunter_card_uses_profile(root: Path) -> bool:
    source = root / "app/src/main/java/com/huntersystem/app"
    dashboard = (source / "MonarchDashboardV42.kt").read_text(encoding="utf-8")
    artwork = (source / "HunterEvolutionArtworkV43.kt").read_text(encoding="utf-8")
    assets = root / "app/src/main/assets/hunter-card-evolution"

    def compact(text: str) -> str:
        return re.sub(r"\s+", "", text)

    hero = dashboard.partition("fun MonarchDashboardHero(")[2].partition("fun MonarchDashboardWelcome(")[0]
    card = artwork.partition("fun BoxScope.HunterCardArtwork(")[2].partition("fun hunterEvolutionAssetPath(")[0]
    resolver = artwork.partition("fun HunterEvolutionImage(")[2]
    mappings = {
        "hunter-male": "azul", "hunter-female": "plateada", "reader-female": "violeta",
        "guardian": "guardiana", "explorer": "explorador", "sentinel": "centinela",
    }
    expected = {f"{name}-{rank}.webp" for name in mappings.values() for rank in "edcbas"}

    def webp(path: Path) -> bool:
        with path.open("rb") as image:
            header = image.read(12)
        return header[:4] == b"RIFF" and header[8:12] == b"WEBP"

    hero_code = compact(hero)
    art_code = compact(artwork)
    resolver_code = compact(resolver)
    return (
        'valappearance=store.state.o("appearance33")' in hero_code
        and 'valselectedScene=appearance.s("scene","auto")' in hero_code
        and 'valxp=stats.i("xp").coerceAtLeast(0)' in hero_code
        and 'valrank=RankXp.rank(xp)' in hero_code
        and 'HunterCardArtwork(appearance.s("collection","hunter"),profile.s("gender"),rank,selectedScene,c.panel)' in hero_code
        and 'AssetImage(chosenSceneArtwork(scene),' in compact(card)
        and 'HunterEvolutionImage(collection,gender,rank,profileMonarchHunterArtwork(collection,gender,rank),' in compact(card)
        and all(f'"{key}"to"{value}"' in art_code for key, value in mappings.items())
        and 'return"hunter-card-evolution/$art-${hunterArtRank(rank)}.webp"' in art_code
        and 'upgradedHunterArtwork(collection,gender,rank)' in resolver_code
        and 'listOfNotNull(upgraded,original,fallback)' in resolver_code
        and 'context.assets.open(path)' in resolver_code
        and 'AssetImage(available,' in resolver_code
        and expected == {item.name for item in assets.glob("*.webp")}
        and all(webp(assets / name) for name in expected)
    )
