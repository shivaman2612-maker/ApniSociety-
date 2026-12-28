---
name: "APNI SOCIETY — Digital Society OS"
description: "A clean, fintech-grade Material Design 3 system for Indian residential housing societies, pairing deeptrust navy and emerald teal on crisp neutral surfaces."
---

## Overview

APNI SOCIETY is a modern Indian residential management platform ("Aapki Society, Aapka Digital Management"). The visual language blends Material Design 3 clarity with fintech-grade numerical precision—built for Admins, Residents, and Security Guards on Android devices. Surfaces are calm, light-first, and card-based, relying on generous whitespace, tonal layering, and crisp 1px borders rather than heavy shadows or decorative gradients.

## Colors

The palette is derived directly from the **Apni Society** emblem—pairing deep heritage navy and vibrant emerald green with warm saffron orange accents on a soft cream canvas.

- **Primary (`#0E2855`):** Deep Navy from the "Apni" wordmark and arch frame for primary actions and active navigation.
- **Secondary (`#0A8754`):** Emerald Green from the "Society" wordmark and lotus leaves for verified states and secondary actions.
- **Warm Saffron (`#EE7B1A`):** Lotus-petal and rooftop orange for highlights, pending badges, and warm accents.
- **Background (`#FAF8F3`) & Card (`#FFFFFF`):** Warm cream canvas matching the logo backdrop with crisp white elevated cards.

```yaml
colors:
  primary: "#0E2855"
  on-primary: "#FFFFFF"
  primary-container: "#EBF0F9"
  on-primary-container: "#081B3D"
  secondary: "#0A8754"
  on-secondary: "#000503"
  secondary-container: "#E2F4EC"
  on-secondary-container: "#053B24"
  secondary-dark: "#076E43"
  on-secondary-dark: "#FFFFFF"
  surface: "#FAF8F3"
  surface-container-lowest: "#FFFFFF"
  surface-container-low: "#F3EFE6"
  surface-container: "#FFFFFF"
  surface-container-high: "#EAE4D7"
  on-surface: "#0E2855"
  on-surface-variant: "#4A5568"
  muted-text: "#64748B"
  outline: "#8E909A"
  outline-variant: "#E2DDD2"
  success: "#0A8754"
  on-success: "#030303"
  success-container: "#E2F4EC"
  on-success-container: "#053B24"
  warning: "#EE7B1A"
  on-warning: "#2A1200"
  warning-container: "#FFF0E2"
  on-warning-container: "#5C2B00"
  error: "#E05252"
  on-error: "#1B1B1B"
  error-container: "#FFEDEB"
  on-error-container: "#68000E"
```

## Typography

**Wix Madefor Display** brings geometric authority to headings and metric figures, paired with **Instrument Sans** for clean, legible body copy and **Source Code Pro** for OTPs, flat codes, vehicle numbers, and receipt IDs. All currency, counts, and timestamps use `tabular-nums`.

```yaml
typography:
  display-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Wix Madefor Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Wix Madefor Display"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.1px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-md:
    fontFamily: "Source Code Pro"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.2px
```

## Layout & Spacing

Mobile-first Android layout (`390px` viewport) with a 16px outer horizontal gutter, 12px–16px vertical card rhythm, and a strict 4px/8px grid. Bottom navigation bars sit at a fixed 68px height with generous safe-area clearance above (`pb-24` on scrollable main content).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 24px
  page-margin: 16px
```

## Elevation & Depth

APNI SOCIETY avoids heavy drop shadows and decorative gradients. Cards sit on `#FFFFFF` (`surface-container`) against `#F5F7FA` (`surface`), separated by subtle 1px `outline-variant` (`#E0E2ED`) borders and ultra-soft ambient elevation (`shadow-sm` only for floating action bars or bottom navigation).

## Shapes

Friendly, structured Material Design 3 geometry. Cards use `16px` (`lg`), buttons and form inputs use `12px` (`md`), and status badges, filter chips, and avatars use `full`.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are crisp and immediate for fast daily utility (approving a visitor, paying a bill, logging a gate entry).

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Tone:** Warm, trustworthy, and practical—clear English with familiar Indian residential terminology (Flat, Wing, Society, Maintenance, Gate Pass, Watchman/Security).
- **Formatting:** Indian Rupee (`₹`) with Indian comma grouping (`₹4,500`, `₹12,45,000`), `+91` mobile numbers, and `DD MMM YYYY` dates.
- **Action Labels:** Specific verb phrases (`Pay ₹4,500`, `Approve Entry`, `Generate QR Pass`, `Raise Complaint`) rather than generic `Submit` or `OK`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
