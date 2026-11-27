import { useEffect, useState } from "react";
import { usePathname, useRouter } from "next/navigation";
import { getSessionId, isGameFinished } from "@/lib/session";
import { GAME_PHASE_PATHS, PHASE_BOUND_PATHS } from "@/lib/gamePhase";
import { apiGet } from "@/lib/apiClient";

export const useRequireActiveGame = (): boolean => {
    const router = useRouter();
    const pathname = usePathname();
    const [verifiedPathname, setVerifiedPathname] = useState<string | null>(null);

    const phaseReady = !PHASE_BOUND_PATHS.has(pathname) ||
                        verifiedPathname === pathname;

    useEffect(() => {
        let cancelled = false;

        if (isGameFinished()) {
            router.replace("/gameover");
            return () => {
                cancelled = true;
            };
        }

        if (!getSessionId()) {
            router.replace("/");
            return () => {
                cancelled = true;
            };
        }

        if (!PHASE_BOUND_PATHS.has(pathname)) {
            return () => {
                cancelled = true;
            };
        }

        const restoreScreen = async () => {
            try {
                const state = await apiGet("/move/status");
                if (cancelled) return;

                const targetPath = GAME_PHASE_PATHS[state.phase];

                if (targetPath && targetPath !== pathname) {
                    router.replace(targetPath);
                    return;
                }

                setVerifiedPathname(pathname)
            } catch {
                if (!cancelled) {
                    setVerifiedPathname(pathname);
                }
            }
        };

        void restoreScreen();

        return () => {
            cancelled = true;
        };

    }, [pathname, router]);

    return phaseReady;
};
