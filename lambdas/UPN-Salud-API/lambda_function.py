import json
import boto3
import uuid
from datetime import datetime
from decimal import Decimal
from boto3.dynamodb.conditions import Key

TABLE_NAME = "UpnSaludData"
API_KEY = "upn-salud-demo-123"

dynamodb = boto3.resource("dynamodb")
table = dynamodb.Table(TABLE_NAME)


class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            if obj % 1 == 0:
                return int(obj)
            return float(obj)
        return super(DecimalEncoder, self).default(obj)


def build_response(status_code, body):
    return {
        "statusCode": status_code,
        "headers": {
            "Content-Type": "application/json",
            "Access-Control-Allow-Origin": "*",
            "Access-Control-Allow-Headers": "content-type,x-api-key",
            "Access-Control-Allow-Methods": "GET,POST,PATCH,OPTIONS"
        },
        "body": json.dumps(body, cls=DecimalEncoder)
    }


def get_method(event):
    return event.get("requestContext", {}).get("http", {}).get("method", "")


def get_path(event):
    return event.get("rawPath", "/")


def get_body(event):
    raw_body = event.get("body")
    if not raw_body:
        return {}
    return json.loads(raw_body)


def check_api_key(event):
    headers = event.get("headers") or {}
    return headers.get("x-api-key") == API_KEY


def lambda_handler(event, context):
    method = get_method(event)
    path = get_path(event)

    if method == "OPTIONS":
        return build_response(200, {"message": "OK"})

    if not check_api_key(event):
        return build_response(401, {"error": "API key inválida"})

    try:
        if method == "POST" and path == "/profile":
            return save_profile(event)

        if method == "GET" and path == "/profile":
            return get_profile(event)

        if method == "POST" and path == "/habits":
            return save_habit(event)

        if method == "GET" and path == "/habits":
            return get_habits(event)

        if method == "POST" and path == "/reminders":
            return save_reminder(event)

        if method == "GET" and path == "/reminders":
            return get_reminders(event)

        if method == "PATCH" and path == "/reminders":
            return update_reminder(event)

        return build_response(404, {"error": "Ruta no encontrada", "path": path, "method": method})

    except Exception as e:
        return build_response(500, {"error": str(e)})


def save_profile(event):
    body = get_body(event)

    user_id = body.get("userId", "demo-user")

    item = {
        "userId": user_id,
        "sortKey": "PROFILE",
        "type": "PROFILE",
        "name": body.get("name", ""),
        "email": body.get("email", ""),
        "career": body.get("career", ""),
        "cycle": body.get("cycle", ""),
        "age": body.get("age", ""),
        "weight": body.get("weight", ""),
        "height": body.get("height", ""),
        "updatedAt": datetime.utcnow().isoformat()
    }

    table.put_item(Item=item)

    return build_response(201, {
        "message": "Perfil guardado",
        "item": item
    })


def get_profile(event):
    params = event.get("queryStringParameters") or {}
    user_id = params.get("userId", "demo-user")

    result = table.get_item(
        Key={
            "userId": user_id,
            "sortKey": "PROFILE"
        }
    )

    return build_response(200, {
        "item": result.get("Item")
    })


def save_habit(event):
    body = get_body(event)

    user_id = body.get("userId", "demo-user")
    date = body.get("date")
    habit_type = body.get("habitType")

    if not date or not habit_type:
        return build_response(400, {
            "error": "date y habitType son obligatorios"
        })

    item = {
        "userId": user_id,
        "sortKey": f"HABIT#{date}#{habit_type}",
        "type": "HABIT",
        "date": date,
        "habitType": habit_type,
        "value": body.get("value", 0),
        "unit": body.get("unit", ""),
        "notes": body.get("notes", ""),
        "updatedAt": datetime.utcnow().isoformat()
    }

    table.put_item(Item=item)

    return build_response(201, {
        "message": "Hábito guardado",
        "item": item
    })


def get_habits(event):
    params = event.get("queryStringParameters") or {}
    user_id = params.get("userId", "demo-user")
    date = params.get("date")

    prefix = f"HABIT#{date}" if date else "HABIT#"

    result = table.query(
        KeyConditionExpression=Key("userId").eq(user_id) & Key("sortKey").begins_with(prefix)
    )

    return build_response(200, {
        "items": result.get("Items", [])
    })


def save_reminder(event):
    body = get_body(event)

    user_id = body.get("userId", "demo-user")
    reminder_id = body.get("reminderId", str(uuid.uuid4()))

    item = {
        "userId": user_id,
        "sortKey": f"REMINDER#{reminder_id}",
        "type": "REMINDER",
        "reminderId": reminder_id,
        "title": body.get("title", ""),
        "emoji": body.get("emoji", "🔔"),
        "time": body.get("time", ""),
        "enabled": bool(body.get("enabled", True)),
        "createdAt": datetime.utcnow().isoformat()
    }

    table.put_item(Item=item)

    return build_response(201, {
        "message": "Recordatorio guardado",
        "item": item
    })


def get_reminders(event):
    params = event.get("queryStringParameters") or {}
    user_id = params.get("userId", "demo-user")

    result = table.query(
        KeyConditionExpression=Key("userId").eq(user_id) & Key("sortKey").begins_with("REMINDER#")
    )

    return build_response(200, {
        "items": result.get("Items", [])
    })


def update_reminder(event):
    body = get_body(event)

    user_id = body.get("userId", "demo-user")
    reminder_id = body.get("reminderId")
    enabled = body.get("enabled")

    if not reminder_id:
        return build_response(400, {
            "error": "reminderId es obligatorio"
        })

    result = table.update_item(
        Key={
            "userId": user_id,
            "sortKey": f"REMINDER#{reminder_id}"
        },
        UpdateExpression="SET enabled = :enabled, updatedAt = :updatedAt",
        ExpressionAttributeValues={
            ":enabled": bool(enabled),
            ":updatedAt": datetime.utcnow().isoformat()
        },
        ReturnValues="ALL_NEW"
    )

    return build_response(200, {
        "message": "Recordatorio actualizado",
        "item": result.get("Attributes")
    })