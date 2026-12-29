package com.observador;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Cega: segue o barulho de quem anda sem agachar. */
public class Enfermeira extends Sussurrador {
    public Enfermeira(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }
}
