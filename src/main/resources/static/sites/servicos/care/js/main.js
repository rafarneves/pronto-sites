/* Template "Care": menu mobile, link ativo, carrosséis e FAQ.
   Os dados do cliente (nome, telefone, WhatsApp) já vêm prontos do Thymeleaf. */
(() => {
  "use strict";
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const reduce = matchMedia("(prefers-reduced-motion: reduce)").matches;

  // Menu mobile
  const burger = document.querySelector(".burger");
  const menu = document.getElementById("menu");
  if (burger && menu) {
    const setMenu = open => {
      menu.classList.toggle("open", open);
      burger.setAttribute("aria-expanded", open);
      burger.setAttribute("aria-label", open ? "Fechar menu" : "Abrir menu");
    };
    burger.addEventListener("click", () => setMenu(!menu.classList.contains("open")));
    menu.addEventListener("click", e => e.target.closest("a") && setMenu(false));
    addEventListener("keydown", e => e.key === "Escape" && setMenu(false));
  }

  // Link ativo conforme a rolagem
  const links = $$("#menu a");
  const spy = new IntersectionObserver(entries => entries.forEach(en => {
    if (!en.isIntersecting) return;
    const hit = links.find(a => a.hash === "#" + en.target.id);
    if (hit) links.forEach(a => a.classList.toggle("active", a === hit));
  }), { rootMargin: "-45% 0px -50% 0px" });
  links.forEach(a => { const s = document.querySelector(a.hash); if (s) spy.observe(s); });

  // Carrosséis (as setas dão a volta no fim)
  $$("[data-carousel]").forEach(box => {
    const track = box.querySelector(".track");
    const prev = box.querySelector("[data-prev]");
    const next = box.querySelector("[data-next]");
    if (!track || !track.firstElementChild || !prev || !next) return;
    const go = dir => {
      const step = track.firstElementChild.getBoundingClientRect().width + parseFloat(getComputedStyle(track).columnGap);
      const max = track.scrollWidth - track.clientWidth;
      let left = track.scrollLeft + dir * step;
      if (dir > 0 && track.scrollLeft >= max - 2) left = 0;
      if (dir < 0 && track.scrollLeft <= 2) left = max;
      track.scrollTo({ left, behavior: reduce ? "auto" : "smooth" });
    };
    prev.addEventListener("click", () => go(-1));
    next.addEventListener("click", () => go(1));
  });

  // FAQ: abre/fecha com animação de altura, um aberto por vez
  const faqs = $$(".faq-item");
  const ease = "cubic-bezier(.4,0,.2,1)";
  const animate = (d, open) => {
    if (d._anim) d._anim.cancel();
    const sum = d.querySelector("summary");
    const start = d.offsetHeight;
    d.classList.toggle("is-open", open);
    if (open) d.open = true;
    const sumH = parseFloat(getComputedStyle(sum).minHeight) || sum.offsetHeight;
    const end = open ? d.scrollHeight : sumH;
    if (reduce) { d.open = open; return; }
    d._anim = d.animate({ height: [start + "px", end + "px"] }, { duration: 380, easing: ease });
    d._anim.onfinish = () => { d._anim = null; if (!open) d.open = false; };
  };
  faqs.forEach(d => {
    if (d.open) d.classList.add("is-open");
    d.querySelector("summary").addEventListener("click", e => {
      e.preventDefault();
      const opening = !d.classList.contains("is-open");
      if (opening) faqs.forEach(o => o !== d && o.classList.contains("is-open") && animate(o, false));
      animate(d, opening);
    });
  });
})();
