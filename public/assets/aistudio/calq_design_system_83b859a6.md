---
name: "CALQ Design System"
description: "Architectural, high-precision mobile design system for CALQ — a modern scientific and educational Android calculator app."
---

## Overview

CALQ is built around **architectural minimalism and mathematical clarity**. Every surface, hairline divider, and numeral is calibrated so students and everyday users can read expressions, matrices, graphs, and formulas at a glance without visual noise.

- **Brand Personality:** Precise, calm, confident, and purposeful.
- **Design Style:** Swiss-grid minimalism adapted for native Android (Jetpack Compose). Surfaces rely on warm ivory tones in light mode and deep charcoal in dark mode, separated by crisp `1px` hairline dividers rather than heavy shadows, gradients, or decorative cards.
- **Accent Discipline:** Vivid coral-red (`#F43F50`) is CALQ's signature. It is reserved strictly for the brand mark (`Q`), primary arithmetic operators, active navigation/mode selections, and primary actions.

## Colors

The palette pairs warm ivory (`#F8F6F2`) and near-black ink (`#111111`) in light mode with deep charcoal (`#141413`) and warm off-white (`#F5F3EE`) in dark mode. Coral-red (`#F43F50`) serves as the signature accent, while a deeper crimson (`#C91F30`) ensures WCAG AA contrast (`>= 4.5:1`) for small white-text primary buttons.

- **Brand Accent (`accent`):** `#F43F50` — used for the CALQ `Q` mark, large operator glyphs, active indicators, and graph series 1.
- **Primary (`primary`):** Adapts between light (`#C91F30`) and dark (`#FF5A68`) for accessible button fills and interactive highlights.
- **Surfaces:** Tonal stepping from `background` → `surface` → `surface-container-low` → `surface-container` → `surface-container-high` without pure `#000000` in dark mode.
- **Graph & Semantic Series:** `tertiary` (`#007A63` / `#47BE9D`) and `secondary` (`#2B59C3` / `#7AA2FF`) differentiate multiple plotted functions alongside `accent`.

```yaml
colors:
  accent: "#F43F50"
  on-accent: "#1E1E1E"
  light:
    primary: "#C91F30"
    on-primary: "#FFFFFF"
    primary-container: "#FFEDEC"
    on-primary-container: "#680013"
    secondary: "#2B59C3"
    on-secondary: "#FFFFFF"
    secondary-container: "#E8EEFF"
    on-secondary-container: "#0F296B"
    tertiary: "#007A63"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#E0F5F0"
    on-tertiary-container: "#00382B"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F8F6F2"
    on-background: "#111111"
    surface: "#F8F6F2"
    surface-dim: "#ECE9E2"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F3F0EA"
    surface-container: "#ECE8E0"
    surface-container-high: "#E4DFD6"
    surface-container-highest: "#DAD4CA"
    on-surface: "#111111"
    on-surface-variant: "#5C5A56"
    outline: "#8C8881"
    outline-variant: "#E2DFD9"
    inverse-surface: "#1C1C1A"
    inverse-on-surface: "#F5F3EE"
    inverse-primary: "#FF5A68"
  dark:
    primary: "#FF5A68"
    on-primary: "#2B0005"
    primary-container: "#5C101B"
    on-primary-container: "#FFDAD9"
    secondary: "#7AA2FF"
    on-secondary: "#0A1E52"
    secondary-container: "#1B3370"
    on-secondary-container: "#DCE5FF"
    tertiary: "#47BE9D"
    on-tertiary: "#002920"
    tertiary-container: "#004D3C"
    on-tertiary-container: "#BAFFE6"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#141413"
    on-background: "#F5F3EE"
    surface: "#141413"
    surface-dim: "#0F0F0E"
    surface-bright: "#2A2A27"
    surface-container-lowest: "#10100F"
    surface-container-low: "#1C1C1A"
    surface-container: "#242422"
    surface-container-high: "#2E2E2B"
    surface-container-highest: "#383834"
    on-surface: "#F5F3EE"
    on-surface-variant: "#A8A49C"
    outline: "#73706A"
    outline-variant: "#2F2F2C"
    inverse-surface: "#F5F3EE"
    inverse-on-surface: "#1C1C1A"
    inverse-primary: "#C91F30"
```

## Typography

CALQ uses a three-role system tuned for mathematical legibility and tabular alignment:
- **Display & Headlines (`Mulish`):** Geometric sans-serif with clean apertures for screen titles, prominent calculation results, and keypad numerals.
- **Body & UI Labels (`Instrument Sans`):** Neo-grotesque sans-serif for navigation, descriptions, settings, and controls.
- **Mathematical & Matrix Mono (`Spline Sans Mono`):** Monospace for matrix cells, formula representations, and coordinate readouts.

All numerical results, history rows, and conversion outputs use `tabular-nums`. Every display level above `32px` includes a `-mobile` counterpart for compact Android viewports.

```yaml
typography:
  display-lg:
    fontFamily: "Mulish"
    fontSize: 56px
    fontWeight: 500
    lineHeight: 64px
    letterSpacing: -1.0px
  display-lg-mobile:
    fontFamily: "Mulish"
    fontSize: 48px
    fontWeight: 500
    lineHeight: 54px
    letterSpacing: -0.75px
  display-md:
    fontFamily: "Mulish"
    fontSize: 36px
    fontWeight: 500
    lineHeight: 42px
    letterSpacing: -0.5px
  display-md-mobile:
    fontFamily: "Mulish"
    fontSize: 32px
    fontWeight: 500
    lineHeight: 38px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Mulish"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Mulish"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Mulish"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.3px
  mono-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

CALQ follows an **8dp (8px) base spacing grid** with a 4px micro-step for tight mathematical alignments.
- **Screen Margins:** `16px` horizontal padding on standard mobile screens (`390px`), expanding to `24px` on larger viewports.
- **Touch Targets:** Every interactive element (icon buttons, keypad cells, scientific keys, switches, list rows) maintains a minimum `48px × 48px` hit target.
- **Android Safe Areas:** Top app bars respect system status bar insets; bottom keypad and action bars respect gesture navigation insets.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-12: 12px
  gutter-md: 16px
  gutter-20: 20px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 40px
  page-margin: 16px
  touch-target: 48px
```

## Elevation & Depth

CALQ uses a **flat, hairline-divided surface model**:
- Primary separation is achieved through `1px` `outline-variant` dividers and subtle tonal shifts (`surface` vs `surface-container-low` vs `surface-container-lowest`).
- Avoid drop shadows, blurs, and glassmorphism. Only modal sheets and confirmation dialogs use a subtle `scrim` backdrop (`#000000` at 40% opacity) and crisp `1px` outline.

## Shapes

Geometry is restrained and purposeful:
- **Standard Keypad Grid:** `0px` (`none`) for edge-to-edge architectural grid cells separated by `1px` dividers.
- **Scientific Keys, Chips & Inputs:** `8px` (`DEFAULT`) to `12px` (`md`) for tactile clarity without bubbly excess.
- **Mode Cards, Dialogs & Sheets:** `12px` (`md`) to `16px` (`lg`).
- **Pills & Switches:** `9999px` (`full`).

```yaml
rounded:
  none: 0px
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp, tactile, and understated—matching the feel of a precision instrument:
- **Keypad & Button Press:** `90ms` scale/background feedback (`ease-out`).
- **Drawer & Sheet Enter:** `220ms` decelerating slide (`cubic-bezier(0.2, 0, 0, 1)`).
- **Drawer & Sheet Exit:** `150ms` accelerating slide (`cubic-bezier(0.3, 0, 1, 1)`).
- **Reduced Motion:** Honor Android `ANIMATOR_DURATION_SCALE` / `prefers-reduced-motion` by replacing slides with instant opacity fades.

```yaml
motion:
  state-change:
    duration: 90ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Clear, neutral, mathematically exact. Never playful or verbose.
- **Capitalization:** Title Case for screen titles and mode names (`Formula Library`, `Standard`); Sentence case for descriptions, settings subtitles, and empty states (`No saved calculations yet`).
- **Actions:** Verb-first labels (`Clear history`, `Reset view`, `Copy formula`, `Save calculation`).
- **Numbers & Symbols:** Always use true mathematical glyphs (`×`, `÷`, `−`, `π`, `√`, `²`, `⁻¹`), never ASCII approximations (`*`, `/`, `sqrt`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
