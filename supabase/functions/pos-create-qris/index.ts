const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

Deno.serve(async (request) => {
  if (request.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const serverKey = Deno.env.get("MIDTRANS_SERVER_KEY");
    const isProduction = Deno.env.get("MIDTRANS_PRODUCTION") === "true";
    if (!serverKey) {
      return json({ error: "MIDTRANS_SERVER_KEY belum dikonfigurasi di backend." }, 500);
    }

    const body = await request.json();
    const grossAmount = Number(body.gross_amount);
    const receiptNumber = String(body.receipt_number ?? "");
    if (!Number.isInteger(grossAmount) || grossAmount <= 0) {
      return json({ error: "Nominal pembayaran tidak valid." }, 400);
    }
    if (!receiptNumber) {
      return json({ error: "Nomor struk wajib diisi." }, 400);
    }

    const orderId = `SUSKA-${Date.now()}-${crypto.randomUUID().slice(0, 8)}`;
    const baseUrl = isProduction
      ? "https://api.midtrans.com"
      : "https://api.sandbox.midtrans.com";
    const authorization = `Basic ${btoa(`${serverKey}:`)}`;

    const charge = await fetch(`${baseUrl}/v2/charge`, {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
        Authorization: authorization,
      },
      body: JSON.stringify({
        payment_type: "qris",
        transaction_details: {
          order_id: orderId,
          gross_amount: grossAmount,
        },
        qris: { acquirer: "gopay" },
      }),
    });

    const result = await charge.json();
    if (!charge.ok) {
      return json({ error: result.status_message ?? "Pembayaran QRIS gagal dibuat." }, 502);
    }

    const qrAction = result.actions?.find((action: { name: string }) =>
      action.name === "generate-qr-code"
    );
    if (!qrAction?.url) {
      return json({ error: "Payment gateway tidak mengembalikan kode QRIS." }, 502);
    }

    return json({
      order_id: orderId,
      qr_url: qrAction.url,
      transaction_status: result.transaction_status ?? "pending",
      expires_at: result.expiry_time ?? null,
    });
  } catch (error) {
    return json({ error: error instanceof Error ? error.message : "Kesalahan backend QRIS." }, 500);
  }
});
