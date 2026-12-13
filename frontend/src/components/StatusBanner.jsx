import { useState } from "react";

const KEY = "dikotla-banner-dismissed";

function wasDismissed() {
  try {
    return sessionStorage.getItem(KEY) === "1";
  } catch {
    return false;
  }
}

export default function StatusBanner() {
  const [visible, setVisible] = useState(() => !wasDismissed());

  if (!visible) return null;

  const dismiss = () => {
    try {
      sessionStorage.setItem(KEY, "1");
    } catch {
      /* storage unavailable, hide for this page view only */
    }
    setVisible(false);
  };

  return (
    <div className="status-banner" role="status">
      <span>
        🚧 <strong>Work in progress.</strong> This is the MVP (v1), and more
        features are on the way.
      </span>
      <button type="button" onClick={dismiss} aria-label="Dismiss notice">
        ×
      </button>
    </div>
  );
}