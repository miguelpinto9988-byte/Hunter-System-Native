"""Audita la conexión Perfil → tarjeta de evolución y sus recursos por rango."""
from pathlib import Path
import re


def hunter_card_uses_profile(root: Path) -> bool:
    source = root / "app/src/main/java/com/huntersystem/app"
    dashboard = (source / "MonarchDashboardV42.kt").read_text(encoding="utf-8")
    artwork = (source / "HunterEvolutionArtworkV43.kt").read_text(encoding="utf-8")
    assets = root / "app/src/main/assets"
    picker = (source / "ComposeProfile.kt").read_text(encoding="utf-8")

    def compact(text: str) -> str:
        return re.sub(r"\s+", "", text)

    hero = dashboard.partition("fun MonarchDashboardHero(")[2].partition("fun MonarchDashboardWelcome(")[0]
    card = artwork.partition("fun BoxScope.HunterCardArtwork(")[2].partition("fun hunterEvolutionAssetPath(")[0]
    resolver = artwork.partition("fun HunterEvolutionImage(")[2]
    mappings = {
        "hunter-male": "azul", "hunter-female": "plateada", "reader-female": "violeta",
        "guardian": "guardiana", "explorer": "explorador", "sentinel": "centinela",
    }
    ranks = "edcbas"
    upgraded_assets = assets / "hunter-card-evolution"
    original_assets = assets / "hunter-evolutions-v43"
    expected = {f"{name}-{rank}.webp" for name in mappings.values() for rank in ranks}
    retained = {f"{name}-{rank}.webp" for name in ("reader", "regressor") for rank in ranks}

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
        # The artwork still reads every persisted selection; only its floating-guide
        # clearance is derived from the responsive layout.
        and 'HunterCardArtwork(appearance.s("collection","hunter"),profile.s("gender"),rank,selectedScene,c.panel,floatingCompanionInset=companionArtInset)' in hero_code
        and 'valcompanionArtInset=when{' in hero_code
        and 'floatingCompanionInset.coerceAtMost(maxWidth*.20f)' in compact(card)
        and 'AssetImage(chosenSceneArtwork(scene),' in compact(card)
        and 'HunterEvolutionImage(collection,gender,rank,profileMonarchHunterArtwork(collection,gender,rank),' in compact(card)
        and all(f'"{key}"to"{value}"' in art_code for key, value in mappings.items())
        and 'return"hunter-card-evolution/$art-${hunterArtRank(rank)}.webp"' in art_code
        and 'hunterEvolutionAssetPath(collection,gender,rank)' in resolver_code
        and 'listOf(selected,fallback)' in resolver_code
        and 'hunterEvolutionAssetPath(id,fields.s("gender"),rank)' in compact(picker)
        and '"reader","regressor"->"hunter-evolutions-v43/$who-${hunterArtRank(rank)}.webp"' in art_code
        and 'checkNotNull(upgradedHunterArtwork("hunter",gender,rank))' in art_code
        and 'context.assets.open(path)' in resolver_code
        and 'AssetImage(available,' in resolver_code
        and not any((assets / "hunter-profile-portraits-v43").glob("*.webp"))
        and expected == {item.name for item in upgraded_assets.glob("*.webp")}
        and retained == {item.name for item in original_assets.glob("*.webp")}
        and all(webp(upgraded_assets / name) for name in expected)
        and all(webp(original_assets / name) for name in retained)
    )
