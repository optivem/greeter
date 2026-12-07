---
id: UC-001
title: Greet User
status: implemented
---

# UC-001 Greet User — Acceptance criteria

Narrative: [use-case-narrative.md](use-case-narrative.md). Business rules: [business-rules.md](business-rules.md).

```gherkin
Feature: Greet User

Background:
  Given JSONPlaceholder has user 1 named "Leanne Graham"

Scenario: Should greet the default user
  When the visitor is greeted
  Then the greeting is "Hello, Leanne Graham!"

Scenario: Should greet a user by the name JSONPlaceholder has
  Given JSONPlaceholder has user 2 named "Ervin Howell"
  When the visitor is greeted as user 2
  Then the greeting is "Hello, Ervin Howell!"

Scenario: Should reject a user id that is not a number
  When the visitor is greeted as user "abc"
  Then the request is rejected with "The request contains one or more validation errors"
  And the field error for userId is "User id must be a positive integer"

Scenario: Should reject a user JSONPlaceholder does not know
  Given JSONPlaceholder has no user 9999
  When the visitor is greeted as user 9999
  Then the request is rejected with "User with id 9999 does not exist"

Scenario: Should reject the greeting when JSONPlaceholder is unavailable
  Given JSONPlaceholder is down
  When the visitor is greeted
  Then the request is rejected with "User information can't be retrieved right now"
  And the response is 503, within 5 seconds

Scenario: Should reject the greeting when JSONPlaceholder is slow
  Given JSONPlaceholder answers only after 20 seconds
  When the visitor is greeted
  Then the request is rejected with "User information can't be retrieved right now"
  And the response is 503, within 12 seconds
```
