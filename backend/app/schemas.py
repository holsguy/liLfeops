from datetime import datetime, date
from typing import Optional
from pydantic import BaseModel


# ----- Auth -----
class TokenRequest(BaseModel):
    username: str  # email
    password: str


class RegisterRequest(BaseModel):
    email: str
    password: str
    full_name: Optional[str] = None


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"


# ----- User -----
class UserMeResponse(BaseModel):
    id: int
    email: str
    full_name: Optional[str] = None
    timezone: str = "UTC"
    preferences: Optional[str] = None

    class Config:
        from_attributes = True


class UserMeUpdate(BaseModel):
    full_name: Optional[str] = None
    timezone: Optional[str] = None
    preferences: Optional[str] = None


# ----- Events -----
class EventCreate(BaseModel):
    source: Optional[str] = None
    title: str
    body: Optional[str] = None
    occurred_at: datetime
    triage_status: Optional[str] = "inbox"
    external_id: Optional[str] = None
    raw_payload: Optional[str] = None


class EventResponse(BaseModel):
    id: int
    user_id: int
    source: Optional[str] = None
    title: str
    body: Optional[str] = None
    occurred_at: datetime
    triage_status: str
    external_id: Optional[str] = None
    created_at: datetime

    class Config:
        from_attributes = True


class EventTriageUpdate(BaseModel):
    triage_status: str  # important, later, archived


# ----- Tasks -----
class TaskCreate(BaseModel):
    title: str
    notes: Optional[str] = None
    due_date: Optional[datetime] = None
    goal_id: Optional[int] = None


class TaskResponse(BaseModel):
    id: int
    user_id: int
    goal_id: Optional[int] = None
    title: str
    notes: Optional[str] = None
    status: str
    due_date: Optional[datetime] = None
    snoozed_until: Optional[datetime] = None
    completed_at: Optional[datetime] = None
    created_at: datetime

    class Config:
        from_attributes = True


class TaskUpdate(BaseModel):
    title: Optional[str] = None
    notes: Optional[str] = None
    status: Optional[str] = None
    due_date: Optional[datetime] = None
    snoozed_until: Optional[datetime] = None


# ----- Goals -----
class GoalCreate(BaseModel):
    title: str
    target_date: Optional[date] = None


class GoalResponse(BaseModel):
    id: int
    user_id: int
    title: str
    target_date: Optional[date] = None
    created_at: datetime

    class Config:
        from_attributes = True


class GoalUpdate(BaseModel):
    title: Optional[str] = None
    target_date: Optional[date] = None


# ----- Subscriptions -----
class SubscriptionUpsert(BaseModel):
    merchant: str
    amount: Optional[float] = None
    currency: Optional[str] = None
    cancel_url: Optional[str] = None


class SubscriptionResponse(BaseModel):
    id: int
    user_id: int
    merchant: str
    amount: Optional[float] = None
    currency: Optional[str] = None
    user_intent: Optional[str] = None
    cancel_url: Optional[str] = None
    created_at: datetime

    class Config:
        from_attributes = True


class SubscriptionUpdate(BaseModel):
    user_intent: Optional[str] = None  # keep, cancel, pause
    cancel_url: Optional[str] = None
