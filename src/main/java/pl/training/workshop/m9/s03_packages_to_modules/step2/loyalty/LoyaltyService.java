package pl.training.workshop.m9.s03_packages_to_modules.step2.loyalty;


/** Program lojalnościowy: tylko odczyt salda. Naliczanie robi... moduł zamówień. */
public class LoyaltyService {
    private final LoyaltyPointsRepository loyaltyPointsRepository;

    public LoyaltyService(LoyaltyPointsRepository loyaltyPointsRepository) {
        this.loyaltyPointsRepository = loyaltyPointsRepository;
    }

    public int balanceOf(String customerId) {
        return loyaltyPointsRepository.find(customerId);
    }
}
