package ykkxz.procenciarz;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;

final class RunningGame {
    private RunningGame() {}

    /** Ostatnia liczba wersji 1.21.x. */
    static int patch() {
        Version game = FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion();
        if (game instanceof SemanticVersion version) return version.getVersionComponent(2);
        throw new IllegalStateException("Procenciarz: nieznana wersja gry " + game.getFriendlyString());
    }
}
