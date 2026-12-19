package com.asdflj.ae2thing.client.localization;

import com.asdflj.ae2thing.AE2Thing;

import appeng.core.localization.Localization;

public enum ButtonTooltips implements Localization {

    display("pin"),
    mode_auto("pin"),
    mode_fifo("pin"),
    mode_lru("pin"),
    crafting_rows("pin"),
    fixed("pin"),
    hold_alt("pin"),
    inventory("pin"),
    remove("pin"),
    rows("pin"),
    pin_action("pin"),
    scrolling("pin"),
    toggle("pin"),

    store_action("terminal"),
    mark_action("terminal"),
    left_click("terminal"),
    right_click("terminal"),

    replace("pattern_modifier"),
    clear("pattern_modifier"),

    bind("wireless_connector_terminal"),
    unbind("wireless_connector_terminal"),

    crafting_pattern("infusion_terminal"),
    processing_pattern("infusion_terminal"),

    replan("button"),

    encode_auto_upload_title("encode_auto_upload", "title"),
    encode_auto_upload_desc("encode_auto_upload", "desc_short"),

    pattern_check("dual_interface_terminal"),
    pattern_check_on("dual_interface_terminal"),
    pattern_check_off("dual_interface_terminal"),
    output_selector("dual_interface_terminal"),
    output_selector_ready("dual_interface_terminal"),
    output_selector_amount("dual_interface_terminal"),
    output_selector_current("dual_interface_terminal"),
    output_selector_choose("dual_interface_terminal"),
    output_selector_picker_title("dual_interface_terminal"),
    output_selector_picker_hint("dual_interface_terminal"),
    output_selector_picker_page("dual_interface_terminal"),
    output_selector_open("dual_interface_terminal");

    private final String key;

    ButtonTooltips(String prefix) {
        this.key = prefix + "." + name();
    }

    ButtonTooltips(String prefix, String key) {
        this.key = prefix.isEmpty() ? key : prefix + "." + key;
    }

    @Override
    public String getUnlocalized() {
        return AE2Thing.MODID + ".gui." + this.key;
    }
}
