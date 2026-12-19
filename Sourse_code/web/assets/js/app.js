document.addEventListener("DOMContentLoaded", function () {
    // Sticky header elevation on scroll
    const siteHeader = document.querySelector(".site-header");
    if (siteHeader) {
        const updateHeaderScroll = function () {
            siteHeader.classList.toggle("is-scrolled", window.scrollY > 8);
        };
        updateHeaderScroll();
        window.addEventListener("scroll", updateHeaderScroll, { passive: true });
    }

    // Mobile navbar toggle
    const navToggle = document.getElementById("navToggle");
    if (navToggle) {
        navToggle.addEventListener("click", function () {
            let expanded = false;
            document.querySelectorAll(".nav-links, .nav-actions").forEach(function (el) {
                expanded = el.classList.toggle("open");
            });
            navToggle.setAttribute("aria-expanded", expanded ? "true" : "false");
        });

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape") {
                document.querySelectorAll(".nav-links.open, .nav-actions.open").forEach(function (el) {
                    el.classList.remove("open");
                });
                navToggle.setAttribute("aria-expanded", "false");
            }
        });
    }

    // Mobile dashboard sidebar toggle
    const sidebarToggle = document.getElementById("sidebarToggle");
    const sidebar = document.getElementById("dashboardSidebar");
    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener("click", function () {
            const expanded = sidebar.classList.toggle("open");
            sidebarToggle.setAttribute("aria-expanded", expanded ? "true" : "false");
        });
    }

    // Live pre-order total calculator on product details
    const qtyInput = document.getElementById("orderQuantity");
    const totalDisplay = document.getElementById("estimatedTotal");
    if (qtyInput && totalDisplay) {
        const unitPrice = parseFloat(qtyInput.dataset.unitPrice || "0");
        const maxStock = parseFloat(qtyInput.dataset.maxStock || "0");
        const updateEstimate = function () {
            const qty = parseFloat(qtyInput.value);
            if (isNaN(qty) || qty <= 0) {
                totalDisplay.textContent = "0.00 ETB";
                return;
            }
            const clamped = maxStock > 0 ? Math.min(qty, maxStock) : qty;
            const total = (clamped * unitPrice).toFixed(2);
            totalDisplay.textContent = Number(total).toLocaleString(undefined, {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }) + " ETB";
        };
        qtyInput.addEventListener("input", updateEstimate);
        updateEstimate();
    }

    // Product details interactive multi-image gallery
    const mainImg = document.getElementById("mainProductImage");
    const thumbButtons = document.querySelectorAll(".gallery-thumb-btn");
    if (mainImg && thumbButtons.length > 0) {
        thumbButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                const src = btn.getAttribute("data-src");
                if (src) {
                    mainImg.src = src;
                    thumbButtons.forEach(function (b) { b.classList.remove("active"); });
                    btn.classList.add("active");
                }
            });
        });
    }

    // Password show/hide toggles
    document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) return;
            const show = input.type === "password";
            input.type = show ? "text" : "password";
            btn.textContent = show ? "Hide" : "Show";
            btn.setAttribute("aria-pressed", show ? "true" : "false");
        });
    });

    // Live single & multi-image file preview + JPEG/PNG/WebP & 5MB validation
    const allowedMimes = ["image/jpeg", "image/png", "image/webp"];
    const allowedExts = [".jpg", ".jpeg", ".png", ".webp"];
    const maxBytes = 5 * 1024 * 1024;

    document.querySelectorAll("input[type='file'][data-preview-target]").forEach(function (input) {
        input.addEventListener("change", function () {
            const previewContainerId = input.getAttribute("data-preview-target");
            const previewContainer = document.getElementById(previewContainerId);
            const errorBoxId = input.getAttribute("data-error-target");
            const errorBox = errorBoxId ? document.getElementById(errorBoxId) : null;
            const maxFiles = parseInt(input.getAttribute("data-max-files") || "1", 10);

            if (errorBox) {
                errorBox.textContent = "";
                errorBox.style.display = "none";
            }

            const files = Array.from(input.files || []);
            if (files.length === 0) {
                if (previewContainer && previewContainer.dataset.isGrid === "true") {
                    previewContainer.innerHTML = "";
                }
                return;
            }

            if (files.length > maxFiles) {
                if (errorBox) {
                    errorBox.textContent = "You can select at most " + maxFiles + " image(s).";
                    errorBox.style.display = "block";
                }
                input.value = "";
                return;
            }

            for (let i = 0; i < files.length; i++) {
                const file = files[i];
                const lower = file.name.toLowerCase();
                const extOk = allowedExts.some(function (ext) { return lower.endsWith(ext); });
                const mimeOk = !file.type || allowedMimes.includes(file.type.toLowerCase());
                if (!extOk || !mimeOk) {
                    if (errorBox) {
                        errorBox.textContent = "Unsupported file '" + file.name + "'. Please select JPEG, PNG, or WebP images only.";
                        errorBox.style.display = "block";
                    }
                    input.value = "";
                    return;
                }
                if (file.size > maxBytes) {
                    if (errorBox) {
                        errorBox.textContent = "File '" + file.name + "' exceeds the 5 MB size limit.";
                        errorBox.style.display = "block";
                    }
                    input.value = "";
                    return;
                }
            }

            if (!previewContainer) return;

            if (previewContainer.tagName === "IMG") {
                const reader = new FileReader();
                reader.onload = function (e) {
                    previewContainer.src = e.target.result;
                };
                reader.readAsDataURL(files[0]);
            } else {
                previewContainer.innerHTML = "";
                files.forEach(function (file, idx) {
                    const card = document.createElement("div");
                    card.className = "preview-item";
                    const img = document.createElement("img");
                    img.alt = file.name;
                    const meta = document.createElement("div");
                    meta.className = "preview-meta";
                    meta.textContent = (idx === 0 && maxFiles > 1 ? "[Primary] " : "") + file.name + " (" + Math.round(file.size / 1024) + " KB)";

                    const reader = new FileReader();
                    reader.onload = function (e) {
                        img.src = e.target.result;
                    };
                    reader.readAsDataURL(file);

                    card.appendChild(img);
                    card.appendChild(meta);
                    previewContainer.appendChild(card);
                });
            }
        });
    });

    // Clear file selection buttons
    document.querySelectorAll("[data-clear-file]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const inputId = btn.getAttribute("data-clear-file");
            const input = document.getElementById(inputId);
            if (input) {
                input.value = "";
                input.dispatchEvent(new Event("change"));
            }
        });
    });

    // Inline password-mismatch helper
    function showInlineFormError(form, message) {
        let box = form.querySelector(".js-inline-form-error");
        if (!box) {
            box = document.createElement("div");
            box.className = "alert alert-error js-inline-form-error";
            box.setAttribute("role", "alert");
            form.insertBefore(box, form.firstChild);
        }
        box.textContent = message;
        box.scrollIntoView({ behavior: "smooth", block: "nearest" });
    }

    function clearInlineFormError(form) {
        const box = form.querySelector(".js-inline-form-error");
        if (box) {
            box.remove();
        }
    }

    // Client-side password confirmation, confirmation prompts, and duplicate-submit protection
    document.querySelectorAll("form").forEach(function (form) {
        if (form.hasAttribute("data-confirm-password")) {
            const pwd = form.querySelector("input[name='password'], input[name='newPassword']");
            const confirm = form.querySelector("input[name='confirmPassword']");
            [pwd, confirm].forEach(function (field) {
                if (field) {
                    field.addEventListener("input", function () {
                        clearInlineFormError(form);
                    });
                }
            });
        }

        form.addEventListener("submit", function (e) {
            if (form.dataset.submitting === "true") {
                e.preventDefault();
                return;
            }

            if (form.hasAttribute("data-confirm-password")) {
                const pwd = form.querySelector("input[name='password'], input[name='newPassword']");
                const confirm = form.querySelector("input[name='confirmPassword']");
                if (pwd && confirm && pwd.value !== confirm.value) {
                    e.preventDefault();
                    showInlineFormError(form, "Passwords do not match. Please re-enter carefully.");
                    confirm.focus();
                    return;
                }
            }

            const msg = form.getAttribute("data-confirm");
            if (msg && !window.confirm(msg)) {
                e.preventDefault();
                return;
            }

            // Show loading state on POST forms (after click payload is captured)
            if ((form.method || "get").toLowerCase() === "post") {
                form.dataset.submitting = "true";
                const submitter = e.submitter || form.querySelector("button[type='submit']");
                if (submitter) {
                    const loadingText = submitter.getAttribute("data-loading-text") || "Processing...";
                    setTimeout(function () {
                        submitter.disabled = true;
                        submitter.classList.add("is-loading");
                        submitter.textContent = loadingText;
                    }, 0);
                }
            }
        });
    });
});