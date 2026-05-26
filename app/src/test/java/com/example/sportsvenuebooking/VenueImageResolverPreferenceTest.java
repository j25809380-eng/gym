package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.utils.VenueImageResolver;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class VenueImageResolverPreferenceTest {

    @Test
    public void resolveImageNames_prefersVenueImagesOverDerivedFallback() {
        Venue venue = new Venue();
        venue.setName("Custom Venue");
        venue.setType(VenueType.BASKETBALL);
        venue.setImages(Arrays.asList("venue_football", "venue_football_alt"));

        List<String> images = VenueImageResolver.resolveImageNames(venue);

        assertEquals(Arrays.asList("venue_football", "venue_football_alt"), images);
    }
}
