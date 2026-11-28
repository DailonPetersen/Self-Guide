import "jsr:@supabase/functions-js/edge-runtime.d.ts";

Deno.serve(async (req: Request) => {
  try {
    const body = await req.json();
    const { productId, userId, amount, method } = body;

    if (!productId || !userId || !amount) {
      return new Response(
        JSON.stringify({ error: "productId, userId e amount são obrigatórios" }),
        { status: 400, headers: { "Content-Type": "application/json" } }
      );
    }

    const purchaseId = crypto.randomUUID();
    const qrCodePayload = `00020126580014br.gov.bcb.pix0136${purchaseId}520400005303986540${amount.toFixed(2)}5802BR5925SelfGuide6009Sao Paulo62070503***6304`;

    return new Response(
      JSON.stringify({
        purchaseId,
        qrCode: qrCodePayload,
        copyPaste: qrCodePayload,
        status: "pending",
        expiresAt: new Date(Date.now() + 15 * 60 * 1000).toISOString(),
      }),
      { headers: { "Content-Type": "application/json" } }
    );
  } catch (e) {
    return new Response(JSON.stringify({ error: (e as Error).message }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    });
  }
});
