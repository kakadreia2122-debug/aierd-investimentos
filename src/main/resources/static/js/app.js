const cartKey = "aierd_cart";

function getCart() {
  const raw = localStorage.getItem(cartKey);
  return raw ? JSON.parse(raw) : [];
}

function saveCart(items) {
  localStorage.setItem(cartKey, JSON.stringify(items));
  updateCartCount();
}

function updateCartCount() {
  const el = document.querySelector("[data-cart-count]");
  if (!el) return;
  const count = getCart().reduce((sum, item) => sum + item.quantity, 0);
  el.textContent = count;
}

function addToCart(product) {
  const cart = getCart();
  const existing = cart.find((item) => item.id === product.id);
  if (existing) {
    existing.quantity += 1;
  } else {
    cart.push({ ...product, quantity: 1 });
  }
  saveCart(cart);
}

function removeFromCart(productId) {
  const cart = getCart().filter((item) => item.id !== productId);
  saveCart(cart);
}

function updateQuantity(productId, quantity) {
  const cart = getCart();
  const item = cart.find((p) => p.id === productId);
  if (item) {
    item.quantity = Math.max(1, quantity);
    saveCart(cart);
  }
}

function formatMoney(value) {
  return value.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function initAddToCartButtons() {
  document.querySelectorAll("[data-add-to-cart]").forEach((button) => {
    button.addEventListener("click", () => {
      const product = {
        id: Number(button.dataset.productId),
        name: button.dataset.productName,
        price: Number(button.dataset.productPrice),
        imageUrl: button.dataset.productImage,
      };
      addToCart(product);
      button.textContent = "Adicionado";
      setTimeout(() => (button.textContent = "Adicionar ao carrinho"), 1200);
    });
  });
}

function renderCartPage() {
  const tableBody = document.querySelector("[data-cart-items]");
  if (!tableBody) return;
  const cart = getCart();
  tableBody.innerHTML = "";

  cart.forEach((item) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${item.name}</td>
      <td>${formatMoney(item.price)}</td>
      <td>
        <input type="number" min="1" value="${item.quantity}" data-qty-input data-id="${item.id}" />
      </td>
      <td>${formatMoney(item.price * item.quantity)}</td>
      <td><button class="btn btn-outline" data-remove data-id="${item.id}">Remover</button></td>
    `;
    tableBody.appendChild(row);
  });

  document.querySelectorAll("[data-remove]").forEach((button) => {
    button.addEventListener("click", () => {
      removeFromCart(Number(button.dataset.id));
      renderCartPage();
    });
  });

  document.querySelectorAll("[data-qty-input]").forEach((input) => {
    input.addEventListener("change", () => {
      updateQuantity(Number(input.dataset.id), Number(input.value));
      renderCartPage();
    });
  });

  updateCartSummary();
}

function updateCartSummary() {
  const totalEl = document.querySelector("[data-cart-total]");
  if (!totalEl) return;
  const cart = getCart();
  const total = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
  totalEl.textContent = formatMoney(total);
}

function initCheckout() {
  const checkoutBtn = document.querySelector("[data-checkout]");
  if (!checkoutBtn) return;

  checkoutBtn.addEventListener("click", async () => {
    const paymentMethod = document.querySelector("[name='paymentMethod']")?.value;
    const customerName = document.querySelector("[name='customerName']")?.value?.trim();
    const customerEmail = document.querySelector("[name='customerEmail']")?.value?.trim();
    const customerDocument = document.querySelector("[name='customerDocument']")?.value?.trim();
    const customerPhone = document.querySelector("[name='customerPhone']")?.value?.trim();
    const cart = getCart();
    if (!cart.length) {
      alert("Seu carrinho está vazio.");
      return;
    }
    if (!paymentMethod) {
      alert("Escolha uma forma de pagamento.");
      return;
    }
    if (!customerName || !customerEmail) {
      alert("Informe nome e email para continuar.");
      return;
    }
    if (paymentMethod === "PIX" && !customerDocument) {
      alert("Informe CPF ou CNPJ para pagamento PIX.");
      return;
    }

    const payload = {
      paymentMethod,
      customerName,
      customerEmail,
      customerDocument,
      customerPhone,
      items: cart.map((item) => ({
        productId: item.id,
        quantity: item.quantity,
      })),
    };

    const response = await fetch("/checkout", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });

    if (!response.ok) {
      let message = "Não foi possível finalizar o pedido.";
      try {
        const err = await response.json();
        if (err && err.message) message = err.message;
        if (err && err.detail) message += `\nDetalhe: ${err.detail}`;
      } catch (e) {
        // ignore
      }
      alert(message);
      return;
    }

    const data = await response.json();
    localStorage.setItem("aierd_last_order", JSON.stringify(data));
    saveCart([]);
    if (paymentMethod === "PIX") {
      window.location.href = "/pagamento/pix";
      return;
    }
    window.location.href = "/pedido/confirmado";
  });
}

function renderOrderConfirmation() {
  const container = document.querySelector("[data-order-confirmation]");
  if (!container) return;
  const raw = localStorage.getItem("aierd_last_order");
  if (!raw) return;
  const data = JSON.parse(raw);
  container.querySelector("[data-order-code]").textContent = data.orderCode;
  container.querySelector("[data-order-total]").textContent = formatMoney(Number(data.totalAmount));
  container.querySelector("[data-order-method]").textContent = data.paymentMethod;
  container.querySelector("[data-order-expires]").textContent = new Date(data.expiresAt).toLocaleString("pt-BR");
}

function renderPixPayment() {
  const container = document.querySelector("[data-pix-payment]");
  if (!container) return;
  const raw = localStorage.getItem("aierd_last_order");
  if (!raw) return;
  const data = JSON.parse(raw);
  container.querySelector("[data-pix-code]").textContent = data.orderCode;
  container.querySelector("[data-pix-total]").textContent = formatMoney(Number(data.totalAmount));
  container.querySelector("[data-pix-expires]").textContent = new Date(data.expiresAt).toLocaleString("pt-BR");
  const qrImage = container.querySelector("[data-pix-qr-image]");
  if (qrImage) {
    if (data.pixQrImageUrl) {
      qrImage.src = data.pixQrImageUrl;
    } else if (data.pixQrBase64) {
      qrImage.src = `data:image/png;base64,${data.pixQrBase64}`;
    }
  }
  const copyBtn = container.querySelector("[data-copy-pix]");
  const keyEl = container.querySelector("[data-pix-key]");
  if (keyEl && data.pixQrText) {
    keyEl.textContent = data.pixQrText;
  }
  if (copyBtn) {
    copyBtn.addEventListener("click", () => {
      const key = container.querySelector("[data-pix-key]").textContent.trim();
      navigator.clipboard.writeText(key);
      copyBtn.textContent = "Copiado!";
      setTimeout(() => (copyBtn.textContent = "Copiar chave"), 1200);
    });
  }
}

function initFilters() {
  const categorySelect = document.querySelector("[data-filter-category]");
  const minInput = document.querySelector("[data-filter-min]");
  const maxInput = document.querySelector("[data-filter-max]");
  const cards = document.querySelectorAll("[data-product-card]");
  if (!cards.length) return;

  const applyFilters = () => {
    const category = categorySelect?.value || "";
    const minRaw = (minInput?.value || "").replace(",", ".");
    const maxRaw = (maxInput?.value || "").replace(",", ".");
    const min = minRaw ? Number(minRaw) : 0;
    const max = maxRaw ? Number(maxRaw) : 0;

    cards.forEach((card) => {
      const cardCategory = card.dataset.category;
      const price = Number(String(card.dataset.price).replace(",", "."));
      const matchesCategory = !category || cardCategory === category;
      const matchesMin = !min || price >= min;
      const matchesMax = !max || price <= max;
      card.style.display = matchesCategory && matchesMin && matchesMax ? "block" : "none";
    });
  };

  [categorySelect, minInput, maxInput].forEach((el) => {
    if (el) el.addEventListener("change", applyFilters);
  });

  applyFilters();
}

function initReveal() {
  const elements = document.querySelectorAll(".reveal");
  if (!elements.length) return;
  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add("reveal-visible");
        }
      });
    },
    { threshold: 0.2 }
  );
  elements.forEach((el) => observer.observe(el));
}

window.addEventListener("DOMContentLoaded", () => {
  document.body.classList.add("loaded");
  updateCartCount();
  initAddToCartButtons();
  renderCartPage();
  initCheckout();
  renderOrderConfirmation();
  renderPixPayment();
  initFilters();
  initReveal();
});
