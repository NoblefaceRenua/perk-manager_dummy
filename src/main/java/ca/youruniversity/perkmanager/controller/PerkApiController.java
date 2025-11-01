package ca.youruniversity.perkmanager.controller;

import ca.youruniversity.perkmanager.model.Membership;
import ca.youruniversity.perkmanager.model.Perk;
import ca.youruniversity.perkmanager.model.Product;
import ca.youruniversity.perkmanager.repository.MembershipRepository;
import ca.youruniversity.perkmanager.repository.PerkRepository;
import ca.youruniversity.perkmanager.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/perks")
public class PerkApiController {
    private final PerkRepository perkRepository;
    private final MembershipRepository membershipRepository;
    private final ProductRepository productRepository;

    public PerkApiController(PerkRepository perkRepository,
                             MembershipRepository membershipRepository,
                             ProductRepository productRepository) {
        this.perkRepository = perkRepository;
        this.membershipRepository = membershipRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Perk> all() {
        return perkRepository.findAll();
    }

    @PostMapping
    public Perk create(@RequestBody Map<String, String> body) {
        Perk p = new Perk();
        p.setTitle(body.getOrDefault("title", "Untitled perk"));
        p.setDescription(body.getOrDefault("description", ""));
        p.setRegion(body.getOrDefault("region", "Canada"));
        String expiry = body.get("expiryDate");
        if (expiry != null && !expiry.isEmpty()) {
            p.setExpiryDate(LocalDate.parse(expiry));
        } else {
            p.setExpiryDate(LocalDate.now().plusMonths(1));
        }
        if (body.get("membershipId") != null && !body.get("membershipId").isEmpty()) {
            Long mid = Long.parseLong(body.get("membershipId"));
            membershipRepository.findById(mid).ifPresent(p::setMembership);
        }
        if (body.get("productId") != null && !body.get("productId").isEmpty()) {
            Long pid = Long.parseLong(body.get("productId"));
            productRepository.findById(pid).ifPresent(p::setProduct);
        }
        return perkRepository.save(p);
    }

    @PostMapping("/{id}/vote")
    public ResponseEntity<?> vote(@PathVariable Long id, @RequestParam(defaultValue = "up") String type) {
        return perkRepository.findById(id).map(perk -> {
            int v = perk.getVoteScore() == null ? 0 : perk.getVoteScore();
            if ("down".equalsIgnoreCase(type)) v -= 1;
            else v += 1;
            perk.setVoteScore(v);
            perkRepository.save(perk);
            Map<String, Object> res = new HashMap<>();
            res.put("id", perk.getId());
            res.put("voteScore", perk.getVoteScore());
            return ResponseEntity.ok(res);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/seed")
    public Map<String, Object> seed() {
        if (membershipRepository.count() == 0) {
            membershipRepository.save(new Membership("Visa Infinite", "Visa"));
            membershipRepository.save(new Membership("Air Miles", "Air Miles"));
            membershipRepository.save(new Membership("CAA", "CAA"));
        }
        if (productRepository.count() == 0) {
            productRepository.save(new Product("Movie Ticket", "Entertainment"));
            productRepository.save(new Product("Domestic Flight", "Travel"));
        }
        Map<String, Object> res = new HashMap<>();
        res.put("memberships", membershipRepository.count());
        res.put("products", productRepository.count());
        return res;
    }

    @GetMapping("/lookups")
    public Map<String, Object> lookups() {
        Map<String, Object> res = new HashMap<>();
        res.put("memberships", membershipRepository.findAll());
        res.put("products", productRepository.findAll());
        return res;
    }
}
