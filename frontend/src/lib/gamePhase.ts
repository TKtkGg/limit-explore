export const GAME_PHASE_PATHS: Record<string, string> = {
    EXPLORE: "/explore",
    BATTLE: "/battle",
    CARD: "/card",
    TREASURE: "/treasure",
    SHOP: "/shop",
    PROGRESS: "/progress",
    FINISHED: "/gameover",
}

export const PHASE_BOUND_PATHS = new Set([
    "/battle",
    "/card",
    "/treasure",
    "/shop",
    "/progress",
])