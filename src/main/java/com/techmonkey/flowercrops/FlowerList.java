package com.techmonkey.flowercrops;

import java.util.List;

/** Every vanilla flower that gets seeds: small flowers, tall flowers, flower beds and the cactus flower.
 *  Torchflower and pitcher plant already have their own seeds. */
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
            "closed_eyeblossom",
            "cactus_flower",
            "sunflower",
            "lilac",
            "rose_bush",
            "peony",
            "pink_petals",
            "wildflowers");
}
