package com.tdb.prasadam.order;

import java.math.BigDecimal;

/** How many of an item were sold on a day, and for how much. */
record ItemTotal(Long itemId, String name, Long quantity, BigDecimal amount) {}
