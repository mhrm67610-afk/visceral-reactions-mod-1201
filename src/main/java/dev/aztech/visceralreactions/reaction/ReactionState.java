package dev.aztech.visceralreactions.reaction;

import net.minecraft.nbt.CompoundTag;

public class ReactionState {
    public float pain = 0.0f;
    public float shock = 0.0f;
    public float concussion = 0.0f;
    public float legTrauma = 0.0f;
    public float armTrauma = 0.0f;
    public int clutchTicks = 0;
    public int guardTicks = 0;
    public ClutchSite clutchSite = ClutchSite.NONE;
    public PostureMode posture = PostureMode.NORMAL;

    public float leftElbowBend = 0.0f;
    public float rightElbowBend = 0.0f;
    public float leftKneeBend = 0.0f;
    public float rightKneeBend = 0.0f;

    public void onHit(ClutchSite site, float damage, float maxHealth) {
        float severity = Math.min(1.0f, damage / Math.max(4.0f, maxHealth * 0.45f));

        this.pain = Math.min(1.0f, this.pain + severity * 0.65f);
        this.shock = Math.min(1.0f, this.shock + severity * 0.35f);

        switch (site) {
            case HEAD -> {
                this.concussion = Math.min(1.0f, this.concussion + severity * 0.85f);
                this.guardTicks = Math.max(this.guardTicks, 45);
                this.clutchSite = ClutchSite.HEAD;
                this.clutchTicks = Math.max(this.clutchTicks, 55);
            }
            case CHEST, STOMACH, PELVIS -> {
                this.clutchSite = site;
                this.clutchTicks = Math.max(this.clutchTicks, 80);
                if (severity > 0.45f) {
                    this.guardTicks = Math.max(this.guardTicks, 50);
                }
            }
            case LEFT_ARM, RIGHT_ARM -> {
                this.armTrauma = Math.min(1.0f, this.armTrauma + severity * 0.75f);
                this.clutchSite = site;
                this.clutchTicks = Math.max(this.clutchTicks, 60);
            }
            default -> this.legTrauma = Math.min(1.0f, this.legTrauma + severity * 0.8f);
        }
        recomputePosture();
    }

    public void tickDecay(float healthRatio) {
        pain = Math.max(0.0f, pain - 0.004f);
        concussion = Math.max(0.0f, concussion - 0.003f);
        shock = Math.max(0.0f, shock - (healthRatio > 0.6f ? 0.003f : 0.0008f));
        legTrauma = Math.max(0.0f, legTrauma - 0.0015f);
        armTrauma = Math.max(0.0f, armTrauma - 0.002f);

        if (clutchTicks > 0) clutchTicks--;
        if (clutchTicks == 0) clutchSite = ClutchSite.NONE;
        if (guardTicks > 0) guardTicks--;

        recomputePosture();
    }

    public void recomputePosture() {
        if (legTrauma >= 0.85f || shock >= 0.8f) {
            posture = PostureMode.CRAWLING;
        } else if (legTrauma >= 0.45f) {
            posture = PostureMode.LIMPING;
        } else if (guardTicks > 0 && (pain >= 0.6f || concussion >= 0.5f)) {
            posture = PostureMode.COWERING;
        } else if (guardTicks > 0) {
            posture = PostureMode.GUARDING;
        } else {
            posture = PostureMode.NORMAL;
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("pain", pain);
        tag.putFloat("shock", shock);
        tag.putFloat("concussion", concussion);
        tag.putFloat("legTrauma", legTrauma);
        tag.putFloat("armTrauma", armTrauma);
        tag.putInt("clutchTicks", clutchTicks);
        tag.putInt("guardTicks", guardTicks);
        tag.putInt("clutchSite", clutchSite.ordinal());
        tag.putInt("posture", posture.ordinal());
        return tag;
    }

    public void load(CompoundTag tag) {
        pain = tag.getFloat("pain");
        shock = tag.getFloat("shock");
        concussion = tag.getFloat("concussion");
        legTrauma = tag.getFloat("legTrauma");
        armTrauma = tag.getFloat("armTrauma");
        clutchTicks = tag.getInt("clutchTicks");
        guardTicks = tag.getInt("guardTicks");
        int cs = tag.getInt("clutchSite");
        clutchSite = cs >= 0 && cs < ClutchSite.values().length ? ClutchSite.values()[cs] : ClutchSite.NONE;
        int pm = tag.getInt("posture");
        posture = pm >= 0 && pm < PostureMode.values().length ? PostureMode.values()[pm] : PostureMode.NORMAL;
    }
}
