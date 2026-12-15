# Payments

## Payment object

{
  id: integer
  orderId: string
  amount: number
  method: string
  status: string ("PENDING", "SUCCESS", "FAILED")
  createdAt: datetime (ISO 8601)
}

## GET /api/payments

Returns all payments.

- URL Params: None
- Data Params: None
- Headers: Accept: application/json
- Success Response:
  - Code: 200
  - Content: An array of Payment objects. Returns [] if there are no payments.

## GET /api/payments/order/:orderId

Returns the payment associated with the specified order.

- URL Params: Required: orderId=[string]
- Data Params: None
- Headers: Accept: application/json
- Success Response:
  - Code: 200
  - Content: { <payment_object> }
- Error Response:
  - Code: 404
  - Content: { "message": "Aucun paiement trouvé pour cette commande.", "status": 404 }

## POST /api/payments

Creates a simulated payment for an order. The amount is retrieved from the Orders service.

- URL Params: None
- Data Params:
  {
    "orderId": "order-123",
    "method": "CARD"
  }
- Headers:
  - Content-Type: application/json
  - Accept: application/json
- Success Response:
  - Code: 201
  - Content:
    {
      "id": 1,
      "orderId": "order-123",
      "amount": 350.00,
      "method": "CARD",
      "status": "SUCCESS",
      "createdAt": "2026-12-15T12:00:00Z"
    }
- Error Responses:
  - Code: 400
    Content: { "message": "Le champ method est obligatoire.", "status": 400 }
  - Code: 404
    Content: { "message": "La commande demandée n'existe pas.", "status": 404 }
  - Code: 409
    Content: { "message": "Un paiement existe déjà pour cette commande.", "status": 409 }
  - Code: 502
    Content: { "message": "Le service Orders est indisponible.", "status": 502 }
  - Code: 500
    Content: { "message": "Erreur lors de l'accès aux paiements.", "status": 500 }

## Orders service dependency

Payments calls the following Orders endpoints:

### GET /api/orders/:orderId

- URL Params: Required: orderId=[string]
- Headers: Accept: application/json
- Expected Content:
  {
    "id": "order-123",
    "total": 350.00,
    "status": "PENDING_PAYMENT"
  }

### PATCH /api/orders/:orderId/status

- URL Params: Required: orderId=[string]
- Headers:
  - Content-Type: application/json
  - Accept: application/json
- Data Params:
  {
    "status": "PAID"
  }
- Purpose: Updates the order after a successful simulated payment.