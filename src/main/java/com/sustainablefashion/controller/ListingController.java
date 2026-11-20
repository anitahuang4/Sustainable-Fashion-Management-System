package com.sustainablefashion.controller;

import com.sustainablefashion.service.ListingService;

public class ListingController {
    
    private final ListingService listingService;

    public ListingController() {
        this.listingService = new ListingService();
    }

}
