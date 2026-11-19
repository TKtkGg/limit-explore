import { getSessionId } from "./session";

type CsrfTokenResponse = {
    token?: unknown;
}

let csrfToken: string | null = null;
let csrfRequest: Promise<string> | null = null;

const buildHeaders = (csrfTokenValue?: string): HeadersInit => {
    const headers: Record<string, string> = {
        "Content-Type": "application/json",
    };

    const sessionId = getSessionId();
    if (sessionId) {
        headers["X-Session-Id"] = sessionId;
    }

    if (csrfTokenValue) {
        headers["X-CSRF-TOKEN"] = csrfTokenValue;
    }

    return headers;
};

const getCsrfToken = async (): Promise<string> => {
    if (csrfToken) {
        return csrfToken;
    }

    if (!csrfRequest) {
        csrfRequest = fetch(`${process.env.NEXT_PUBLIC_API_URL}/auth/csrf`, {
            method: "GET",
            credentials: "include",
        }).then(async (response) => {
            if (!response.ok) {
                throw new Error("CSRFトークンを取得できませんでした。");
            }

            const data = (await response.json()) as CsrfTokenResponse;

            if (typeof data.token !== "string" || data.token.length === 0) {
                throw new Error("CSRFトークンが不正です。")
            }

            csrfToken = data.token;
            return data.token;
        })
        .finally(() => {
            csrfRequest = null;
        });  
    }
    return csrfRequest;
};

export const apiGet = async(path: string) => {
    const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}${path}`, {
        method: "GET",
        credentials: "include",
        headers: buildHeaders(),
    });
    if(!response.ok) {
        const error = await response.json().catch(() => null);
        let message = `HTTP ${response.status}`;

        if(typeof error?.message === 'string') {
            message = error.message;
            throw new Error(message);
        } else {
            throw new Error("通信に失敗しました。");
        }
    }
    return response.json();
}

const postRequest = async (
    path: string, 
    body: Record<string, unknown> | undefined, 
    token: string
) => {
    return fetch(`${process.env.NEXT_PUBLIC_API_URL}${path}`, {
        method: "POST",
        credentials: "include",
        headers: buildHeaders(token),
        body: body ? JSON.stringify(body) : undefined,
    });
};

export const apiPost = async(path: string, body?: Record<string, unknown>) => {
    let token = await getCsrfToken();
    let response = await postRequest(path, body, token);

    // セッション切れやログアウト後などで、CSRFトークンが古くなっていた場合、1度だけ再取得して再試行する。
    if (response.status === 403) {
        csrfToken = null;
        token = await getCsrfToken();
        response = await postRequest(path, body, token);
    }
    
    if(!response.ok) {
        const error = await response.json().catch(() => null);
        let message = `HTTP ${response.status}`;

        if(typeof error?.message === 'string') {
            message = error.message;
            throw new Error(message);
        } else {
            throw new Error("通信に失敗しました。");
        }
    }

    if (path === "/auth/logout") {
        csrfToken = null;
    }
    
    return response.json();
}