import { useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import Loader from "../components/Loader";
import { useAuth } from "../context/AuthContext";

export default function OAuthCallback() {
  const { completeLogin } = useAuth();
  const navigate = useNavigate();
  const processed = useRef(false);

  useEffect(() => {
    if (processed.current) return;
    processed.current = true;

    const params = new URLSearchParams(window.location.hash.slice(1));
    const data = {
      accessToken: params.get("accessToken"),
      refreshToken: params.get("refreshToken"),
      userId: params.get("userId"),
    };
    window.history.replaceState(null, "", window.location.pathname);

    if (!data.accessToken || !data.refreshToken || !data.userId) {
      navigate("/login?oauthError=true", { replace: true });
      return;
    }

    completeLogin(data);
    navigate("/dashboard", { replace: true });
  }, [completeLogin, navigate]);

  return <Loader />;
}
