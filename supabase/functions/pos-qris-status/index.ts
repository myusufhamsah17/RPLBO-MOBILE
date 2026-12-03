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
    const orderId = String(body.order_id ?? "");
    if (!orderId) {
      return json({ error: "Order ID wajib diisi." }, 400);
    }

    const baseUrl = isProduction
      ? "https://api.midtrans.com"
      : "https://api.sandbox.midtrans.com";
    const authorization = `Basic ${btoa(`${serverKey}:`)}`;
    const response = await fetch(`${baseUrl}/v2/${encodeURIComponent(orderId)}/status`, {
      headers: {
        Accept: "application/json",
        Authorization: authorization,
      },
    });
    const result = await response.json();
    if (!response.ok) {
      return json({ error: result.status_message ?? "Status QRIS gagal diperiksa." }, 502);
    }

    const status = String(result.transaction_status ?? "pending");
    return json({
      order_id: orderId,
      status,
      paid: status === "settlement",
    });
  } catch (error) {
    return json({ error: error instanceof Error ? error.message : "Kesalahan backend QRIS." }, 500);
  }
});
