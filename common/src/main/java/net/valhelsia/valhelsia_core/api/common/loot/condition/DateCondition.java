package net.valhelsia.valhelsia_core.api.common.loot.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.IntRangePredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.Optional;

/**
 * @author Valhelsia Team
 * @since 2021-10-26
 */
public record DateCondition(Optional<IntRangePredicate> month,
                            Optional<IntRangePredicate> day) implements LootItemCondition {

    public static final MapCodec<DateCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IntRangePredicate.CODEC.optionalFieldOf("month").forGetter(DateCondition::month),
            IntRangePredicate.CODEC.optionalFieldOf("day").forGetter(DateCondition::day)
    ).apply(instance, DateCondition::new));

    public static Builder builder(IntRangePredicate month, IntRangePredicate day) {
        return () -> new DateCondition(Optional.of(month), Optional.of(day));
    }

    public static Builder builder(IntRangePredicate month) {
        return () -> new DateCondition(Optional.of(month), Optional.empty());
    }

    public static Builder builder(int month, int startDay, int endDay) {
        return builder(IntRangePredicate.exact(month), IntRangePredicate.range(startDay, endDay));
    }

    public static Builder builder(int month, int day) {
        return builder(IntRangePredicate.exact(month), IntRangePredicate.exact(day));
    }

    @Override
    public boolean test(LootContext lootContext) {
        LocalDate now = LocalDate.now();
        if (this.month.isPresent() && !this.month.get().test(lootContext, now.getMonthValue())) {
            return false;
        }
        return this.day.isEmpty() || this.day.get().test(lootContext, now.getDayOfMonth());
    }

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        return this.month.isEmpty() && this.day.isEmpty() ? true : null;
    }

    @Override
    public void validate(ValidationContext context) {
        Validatable.validate(context, "month", this.month);
        Validatable.validate(context, "day", this.day);
    }
}