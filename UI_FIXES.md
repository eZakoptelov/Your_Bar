# UI fixes (2026-11-23)

1. Work price screen: removed manual IME-height padding from `ViewPager2`.
   The activity already uses `windowSoftInputMode="adjustResize"`; applying
   the keyboard height as additional pager padding shrank the child page and
   left a blank surface while the keyboard was open. The welding and locksmith
   lists now use the resized viewport and remain scrollable to lower price rows.
2. Cart total: changed `tvCartPrice` from the fixed dark steel-button text color
   to the semantic `text_primary` color, which resolves to dark text in the light
   theme and light text in the dark theme.

No calculation/domain files were modified. The calculation-core SHA-256
manifest was checked after the changes.
