package com.techmonkey.flowercrops;

import java.util.List;

/** Every small vanilla flower that gets seeds (torchflower already has its own). */
final class FlowerList {
    private FlowerList() {
    }

    static final List<String> FLOWERS = List.of(
            "dandelion",
            "golden_dandelion",
            "poppy",
            "blue_orchid",
            "allium",
            "azure_bluet",
            "red_tulip",
            "orange_tulip",
            "white_tulip",
            "pink_tulip",
            "oxeye_daisy",
            "cornflower",
            "lily_of_the_valley",
            "wither_rose",
            "open_eyeblossom",
            "closed_eyeblossom");
}
