package com.kutuphane.factory;

import com.kutuphane.model.user.Member;
import com.kutuphane.model.user.Role;
import com.kutuphane.model.user.Staff;
import com.kutuphane.model.user.User;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * ===================== FACTORY DESENİ =====================
 *
 * Rol bilgisine bakarak doğru türde kullanıcı nesnesi (Member ya da Staff) üretir.
 *
 * Problem: Veritabanından bir satır okunduğunda elimizde yalnızca "MEMBER" veya "STAFF"
 * yazısı vardır. Hangi sınıftan nesne oluşturulacağına karar veren kod
 * ("if (rol == MEMBER) new Member() else new Staff()") giriş, üye kaydı, listeleme
 * gibi birçok yere dağılırdı. Yeni bir rol (ör. Yönetici) eklemek bu yerlerin hepsini
 * değiştirmeyi gerektirirdi.
 *
 * Çözüm: Nesne oluşturma işi tek bir sınıfta toplanır. Kodun geri kalanı yalnızca
 * UserFactory.create(rol) der ve hangi sınıfın oluşturulduğunu bilmek zorunda kalmaz.
 *
 * if-else veya switch kullanılmaz: her rol, kendi nesnesini üreten bir "Supplier"
 * (üretici fonksiyon) ile bir kayıt tablosuna (Map) eklenir. Yeni rol eklemek için
 * yalnızca static bloğa bir satır eklemek yeterlidir.
 *
 * Kullanıldığı yerler:
 *   - UserDao.mapRow()            -> veritabanından okunan satırı doğru nesneye çevirmek
 *   - MemberService.createMember() -> yeni üye oluşturup U0004 gibi numara vermek
 *   - AuthService.login()          -> (UserDao üzerinden) giriş yapanın doğru türde gelmesi
 * =========================================================
 */
public final class UserFactory {

    /** Rol -> o rolün nesnesini üreten fonksiyon. Member::new, "new Member()" demektir. */
    private static final Map<Role, Supplier<User>> CREATORS = new EnumMap<>(Role.class);

    /** Rol -> kullanıcı numarasının ön eki (üyeler U0001, personel P0001). */
    private static final Map<Role, String> NUMBER_PREFIXES = new EnumMap<>(Role.class);

    static {
        register(Role.MEMBER, Member::new, "U");
        register(Role.STAFF, Staff::new, "P");
        // Yeni bir rol eklemek için: register(Role.ADMIN, Admin::new, "Y");
    }

    private UserFactory() {
        // Nesnesi oluşturulmaz; metotlar static'tir.
    }

    private static void register(Role role, Supplier<User> creator, String numberPrefix) {
        CREATORS.put(role, creator);
        NUMBER_PREFIXES.put(role, numberPrefix);
    }

    /** Verilen role uygun, boş bir kullanıcı nesnesi üretir. */
    public static User create(Role role) {
        Supplier<User> creator = CREATORS.get(role);
        if (creator == null) {
            throw new IllegalArgumentException("Tanımlı olmayan rol: " + role);
        }
        return creator.get();
    }

    /** Veritabanındaki "MEMBER" / "STAFF" yazısından nesne üretir. */
    public static User create(String roleName) {
        return create(Role.valueOf(roleName));
    }

    /**
     * Sisteme yeni eklenecek bir kullanıcı üretir ve ona numara verir.
     * Ör. createNew(Role.MEMBER, 4) -> numarası "U0004" olan aktif bir Member nesnesi.
     */
    public static User createNew(Role role, int sequence) {
        User user = create(role);
        user.setUserNo(buildUserNo(role, sequence));
        user.setActive(true);
        return user;
    }

    /** Rolün ön eki + 4 haneli sıra numarası. */
    public static String buildUserNo(Role role, int sequence) {
        return getNumberPrefix(role) + String.format("%04d", sequence);
    }

    public static String getNumberPrefix(Role role) {
        return NUMBER_PREFIXES.get(role);
    }
}
