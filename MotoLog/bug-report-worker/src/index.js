const MAX_SCREENSHOTS = 2;
const MAX_SCREENSHOT_BYTES = 4 * 1024 * 1024;
const ALLOWED_MIME = {
  "image/jpeg": "jpg",
  "image/png": "png",
  "image/webp": "webp",
};

function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8" },
  });
}

async function githubRequest(env, path, method, payload) {
  const res = await fetch(`https://api.github.com${path}`, {
    method,
    headers: {
      Authorization: `Bearer ${env.GITHUB_TOKEN}`,
      Accept: "application/vnd.github+json",
      "User-Agent": "MotoLog-BugReport-Worker",
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  });
  const data = await res.json().catch(() => ({}));
  return { ok: res.ok, status: res.status, data };
}

export default {
  async fetch(request, env) {
    if (request.method !== "POST") {
      return jsonResponse({ ok: false, error: "Method not allowed" }, 405);
    }
    if (!env.GITHUB_TOKEN) {
      return jsonResponse({ ok: false, error: "Server token not configured" }, 500);
    }

    let payload;
    try {
      payload = await request.json();
    } catch {
      return jsonResponse({ ok: false, error: "Invalid JSON" }, 400);
    }

    const description = String(payload?.description ?? "").trim();
    if (!description) {
      return jsonResponse({ ok: false, error: "Description is required" }, 400);
    }

    const rawTitle = String(payload?.title ?? "").trim();
    const title = rawTitle ? `[MotoLog] ${rawTitle.slice(0, 120)}` : `[MotoLog] Zgłoszenie błędu`;
    const deviceInfo = String(payload?.deviceInfo ?? "").trim();

    const rawScreenshots = Array.isArray(payload?.screenshots)
      ? payload.screenshots.slice(0, MAX_SCREENSHOTS)
      : typeof payload?.screenshotBase64 === "string" && payload.screenshotBase64.length > 0
      ? [{ base64: payload.screenshotBase64, mime: payload.screenshotMime ?? "image/jpeg" }]
      : [];

    const uploadedLinks = [];
    for (let i = 0; i < rawScreenshots.length; i++) {
      const item = rawScreenshots[i];
      const base64 = item?.base64;
      if (typeof base64 !== "string" || base64.length === 0) continue;

      const mime = String(item?.mime ?? "image/jpeg");
      const ext = ALLOWED_MIME[mime];
      if (!ext) {
        return jsonResponse({ ok: false, error: "Unsupported image type" }, 400);
      }
      const approxBytes = Math.floor((base64.length * 3) / 4);
      if (approxBytes > MAX_SCREENSHOT_BYTES) {
        return jsonResponse({ ok: false, error: "Screenshot too large" }, 413);
      }

      const fileName = `${Date.now()}-${i + 1}-${crypto.randomUUID().slice(0, 8)}.${ext}`;
      const filePath = `screenshots/${fileName}`;
      const upload = await githubRequest(
        env,
        `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/contents/${filePath}`,
        "PUT",
        {
          message: `Add bug report screenshot ${fileName}`,
          content: base64,
          branch: env.SCREENSHOT_BRANCH,
        }
      );

      if (!upload.ok) {
        return jsonResponse(
          { ok: false, error: "Failed to upload screenshot", details: upload.data?.message },
          502
        );
      }

      const rawUrl = `https://raw.githubusercontent.com/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/${env.SCREENSHOT_BRANCH}/${filePath}`;
      uploadedLinks.push(`![screenshot ${i + 1}](${rawUrl})`);
    }

    const screenshotMarkdown = uploadedLinks.length > 0 ? `\n\n### Zrzuty ekranu\n${uploadedLinks.join("\n\n")}` : "";
    const deviceSection = deviceInfo ? `\n\n### Urządzenie\n\`\`\`\n${deviceInfo}\n\`\`\`` : "";
    const issueBody = `${description}${deviceSection}${screenshotMarkdown}`;

    const issue = await githubRequest(
      env,
      `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/issues`,
      "POST",
      {
        title,
        body: issueBody,
        labels: ["bug"],
      }
    );

    if (!issue.ok) {
      return jsonResponse(
        { ok: false, error: "Failed to create GitHub issue", details: issue.data?.message },
        502
      );
    }

    return jsonResponse(
      {
        ok: true,
        issueNumber: issue.data.number,
        issueUrl: issue.data.html_url,
      },
      201
    );
  },
};
