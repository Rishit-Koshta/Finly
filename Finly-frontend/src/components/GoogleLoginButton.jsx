import { BASE_URL } from "../api/client";

export default function GoogleLoginButton() {
  return (
    <a
      href={`${BASE_URL}/oauth2/authorization/google`}
      className="flex items-center justify-center gap-2 mt-4 border border-ink-700/20 hover:bg-canvas-200 text-ink-800 rounded-sm py-3 transition-colors"
    >
      <span aria-hidden="true" className="font-semibold text-base">G</span>
      Continue with Google
    </a>
  );
}
