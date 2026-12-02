package m4banking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Composite + Flyweight banking account hierarchy:
 * - {@link AccountComponent} defines uniform balance aggregation for leaves and groups.
 * - {@link AccountPlanFlyweight} shares immutable tier metadata across accounts to cut memory use.
 */
public final class AccountHierarchy {

    public record AccountPlanFlyweight(String tierCode, double annualInterestRate, double monthlyFee) {}

    public static final class PlanFlyweightFactory {
        private final Map<String, AccountPlanFlyweight> cache = new HashMap<>();

        public AccountPlanFlyweight getPlan(String tierCode) {
            return cache.computeIfAbsent(tierCode, code -> switch (code) {
                case "GOLD" -> new AccountPlanFlyweight("GOLD", 0.05, 0.0);
                default -> new AccountPlanFlyweight("STANDARD", 0.03, 50.0);
            });
        }

        public int cachedPlanCount() {
            return cache.size();
        }
    }

    public interface AccountComponent {
        String getName();
        double totalBalance();
    }

    public static final class IndividualAccount implements AccountComponent {
        private final String accountId;
        private final double balance;
        private final AccountPlanFlyweight plan; // Shared intrinsic flyweight state

        public IndividualAccount(String accountId, double balance, AccountPlanFlyweight plan) {
            this.accountId = accountId;
            this.balance = balance;
            this.plan = plan;
        }

        @Override public String getName() { return accountId + "[" + plan.tierCode() + "]"; }
        @Override public double totalBalance() { return balance; }
        public AccountPlanFlyweight getPlan() { return plan; }
    }

    public static final class AccountPortfolioGroup implements AccountComponent {
        private final String groupName;
        private final List<AccountComponent> children = new ArrayList<>();

        public AccountPortfolioGroup(String groupName) {
            this.groupName = groupName;
        }

        public void add(AccountComponent component) {
            children.add(component);
        }

        @Override public String getName() { return groupName; }

        @Override
        public double totalBalance() {
            return children.stream().mapToDouble(AccountComponent::totalBalance).sum();
        }
    }
}
