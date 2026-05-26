package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.utils.VenueImageResolver;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class VenueImageResolverTest {

    @Test
    public void resolveImageNames_matchesBasketballVenueByName() {
        assertResolved("天河篮球中心", VenueType.BASKETBALL, "venue_basketball");
    }

    @Test
    public void resolveImageNames_matchesFootballVenueByName() {
        assertResolved("越秀足球公园", VenueType.FOOTBALL, "venue_football");
    }

    @Test
    public void resolveImageNames_matchesBadmintonVenueByName() {
        assertResolved("海珠羽毛球训练馆", VenueType.BADMINTON, "venue_badminton");
    }

    @Test
    public void resolveImageNames_matchesSwimmingVenueByName() {
        assertResolved("天河恒温游泳馆", VenueType.SWIMMING, "venue_swimming");
    }

    @Test
    public void resolveImageNames_matchesTennisVenueByName() {
        assertResolved("大学城网球中心", VenueType.TENNIS, "venue_tennis");
    }

    @Test
    public void resolveImageNames_matchesTableTennisVenueByName() {
        assertResolved("黄埔乒乓球馆", VenueType.TABLE_TENNIS, "venue_table_tennis");
    }

    @Test
    public void resolveImageNames_matchesGymVenueByName() {
        assertResolved("珠江新城综合健身房", VenueType.GYM, "venue_gym");
    }

    @Test
    public void resolveImageNames_matchesVolleyballVenueByName() {
        assertResolved("荔湾排球馆", VenueType.VOLLEYBALL, "venue_volleyball");
    }

    @Test
    public void resolveImageNames_matchesYogaVenueByName() {
        assertResolved("白云瑜伽普拉提馆", VenueType.YOGA, "venue_yoga");
    }

    @Test
    public void resolveImageNames_matchesBoxingVenueByName() {
        assertResolved("番禺拳击训练馆", VenueType.BOXING, "venue_boxing");
    }

    @Test
    public void resolveImageNames_matchesClimbingVenueByName() {
        assertResolved("海心沙攀岩馆", VenueType.CLIMBING, "venue_climbing");
    }

    @Test
    public void resolveImageNames_matchesSquashVenueByName() {
        assertResolved("体育西壁球馆", VenueType.SQUASH, "venue_squash");
    }

    @Test
    public void resolveImageNames_matchesBilliardsVenueByName() {
        assertResolved("越秀台球俱乐部", VenueType.BILLIARDS, "venue_billiards");
    }

    @Test
    public void resolveImageNames_matchesSkatingVenueByName() {
        assertResolved("花城滑冰中心", VenueType.SKATING, "venue_skating");
    }

    @Test
    public void resolveImageNames_matchesArcheryVenueByName() {
        assertResolved("南沙射箭馆", VenueType.ARCHERY, "venue_archery");
    }

    @Test
    public void resolveListImageNames_prefersMoreRecognizableBasketballArtwork() {
        Venue venue = new Venue();
        venue.setName("天河篮球中心");
        venue.setType(VenueType.BASKETBALL);

        List<String> images = VenueImageResolver.resolveListImageNames(venue);

        assertEquals(Arrays.asList("venue_basketball_card", "venue_basketball_alt", "venue_basketball"), images);
    }

    @Test
    public void resolveListImageNames_prefersMoreRecognizableYogaArtwork() {
        Venue venue = new Venue();
        venue.setName("白云瑜伽普拉提馆");
        venue.setType(VenueType.YOGA);

        List<String> images = VenueImageResolver.resolveListImageNames(venue);

        assertEquals(Arrays.asList("venue_yoga_card", "venue_yoga_alt", "venue_yoga"), images);
    }

    @Test
    public void resolveListImageNames_usesDedicatedCardArtworkForBadminton() {
        Venue venue = new Venue();
        venue.setName("海珠羽毛球训练馆");
        venue.setType(VenueType.BADMINTON);

        List<String> images = VenueImageResolver.resolveListImageNames(venue);

        assertEquals(Arrays.asList(
                "venue_badminton_card",
                "venue_badminton_alt",
                "venue_badminton"
        ), images);
    }

    @Test
    public void resolveListImageNames_usesDedicatedCardArtworkForSwimming() {
        Venue venue = new Venue();
        venue.setName("天河恒温游泳馆");
        venue.setType(VenueType.SWIMMING);

        List<String> images = VenueImageResolver.resolveListImageNames(venue);

        assertEquals(Arrays.asList(
                "venue_swimming_card",
                "venue_swimming_alt",
                "venue_swimming"
        ), images);
    }

    @Test
    public void resolveListImageNames_usesDedicatedCardArtworkForTableTennis() {
        Venue venue = new Venue();
        venue.setName("黄埔乒乓球馆");
        venue.setType(VenueType.TABLE_TENNIS);

        List<String> images = VenueImageResolver.resolveListImageNames(venue);

        assertEquals(Arrays.asList(
                "venue_table_tennis_card",
                "venue_table_tennis_alt",
                "venue_table_tennis"
        ), images);
    }

    private void assertResolved(String name, VenueType type, String baseName) {
        Venue venue = new Venue();
        venue.setName(name);
        venue.setType(type);

        List<String> images = VenueImageResolver.resolveImageNames(venue);
        assertEquals(Arrays.asList(baseName, baseName + "_alt"), images);
    }
}
