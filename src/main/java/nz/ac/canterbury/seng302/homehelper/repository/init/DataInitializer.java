package nz.ac.canterbury.seng302.homehelper.repository.init;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RenovationRepository renovationRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final RoomRepository roomRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(RenovationRepository renovationRepository, UserRepository userRepository, TaskRepository taskRepository, RoomRepository roomRepository, UserService userService, PasswordEncoder passwordEncoder) {
        this.renovationRepository = renovationRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.roomRepository = roomRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() != 0)
            return;

        User user = createDefaultUser();
        userRepository.save(user);
        createKitchenRenovation(user);
        createBathroomRenovation(user);
    }

    private User createDefaultUser() {
        String password = passwordEncoder.encode("Abc123!!");
        User user = new User("Jane", "Doe", "jane.doe@gmail.com", password, password);
        user.setActivated(true);
        user.setId(1L);
        user.setImage("images/1.png");
        return user;
    }

    private void createKitchenRenovation(User user) {
        Renovation renovation = new Renovation("Modern Kitchen Remodel",
                "Complete overhaul of the kitchen including new cabinets, countertops, and appliances. The goal is to create a more open and functional cooking space.");
        renovation.setUser(user);
        renovationRepository.save(renovation);

        Room kitchen = new Room(renovation, "Kitchen");
        kitchen = roomRepository.save(kitchen);

        Task task1 = new Task(renovation, "Install new cabinets",
                "Replace old cabinets with custom-made, modern cabinets.", "carpentry.png");
        task1 = taskRepository.save(task1);

        Task task2 = new Task(renovation, "Replace countertops with quartz",
                "Install durable and stylish quartz countertops to replace the old ones.", "house.png");
        task2 = taskRepository.save(task2);

        Task task3 = new Task(renovation, "Upgrade appliances to energy-efficient models",
                "Replace old appliances with new energy-efficient models to save on electricity bills.", "electrical.png");
        task3 = taskRepository.save(task3);

        task1.getRooms().add(kitchen);
        task2.getRooms().add(kitchen);
        task3.getRooms().add(kitchen);

        renovation.addTask(task1);
        renovation.addTask(task2);
        renovation.addTask(task3);

        renovationRepository.save(renovation);
    }

    private void createBathroomRenovation(User user) {
        Renovation renovation = new Renovation("Luxury Bathroom Remodel",
                "A complete renovation to transform the bathroom into a modern, luxury retreat with high-end fixtures, flooring, and a spa-like atmosphere.");
        renovation.setUser(user);
        renovationRepository.save(renovation);

        Room bathroom = new Room(renovation, "Bathroom");
        bathroom = roomRepository.save(bathroom);

        // Create tasks for the bathroom renovation
        Task task1 = new Task(renovation, "Remove old bathtub and install a freestanding tub",
                "Remove the outdated bathtub and replace it with a modern, freestanding soaking tub.", "plumbing.png");
        task1 = taskRepository.save(task1);

        Task task2 = new Task(renovation, "Install walk-in shower with rain showerhead",
                "Install a custom walk-in shower with a rain showerhead for a luxurious showering experience.", "plumbing.png");
        task2 = taskRepository.save(task2);

        Task task3 = new Task(renovation, "Replace old toilet with high-efficiency model",
                "Replace the old toilet with a modern, water-saving model to reduce water usage.", "plumbing.png");
        task3 = taskRepository.save(task3);

        Task task4 = new Task(renovation, "Install heated floors",
                "Install underfloor heating to keep the bathroom warm during the colder months.", "hvac.png");
        task4 = taskRepository.save(task4);

        Task task5 = new Task(renovation, "Upgrade lighting with LED recessed lights",
                "Replace old lighting fixtures with energy-efficient LED recessed lights to brighten the space.", "electrical.png");
        task5 = taskRepository.save(task5);

        Task task6 = new Task(renovation, "Add a large vanity with dual sinks",
                "Install a large vanity with dual sinks to provide ample storage and counter space.", "furniture.png");
        task6 = taskRepository.save(task6);

        Task task7 = new Task(renovation, "Install a large mirror above the vanity",
                "Install a large, modern mirror above the vanity to enhance the bathroom's appearance.", "house.png");
        task7 = taskRepository.save(task7);

        Task task8 = new Task(renovation, "Replace flooring with marble tiles",
                "Install elegant marble tiles on the floor to give the bathroom a luxurious look.", "flooring.png");
        task8 = taskRepository.save(task8);

        Task task9 = new Task(renovation, "Add custom cabinetry for extra storage",
                "Install custom cabinetry for additional storage space, including shelves and drawers.", "carpentry.png");
        task9 = taskRepository.save(task9);

        Task task10 = new Task(renovation, "Install new towel racks and hooks",
                "Replace old towel racks and hooks with modern fixtures for better functionality and design.", "house.png");
        task10 = taskRepository.save(task10);

        Task task11 = new Task(renovation, "Install new shower doors",
                "Replace old shower doors with clear, tempered glass doors for a sleek, modern look.", "door.png");
        task11 = taskRepository.save(task11);

        Task task12 = new Task(renovation, "Replace bathroom fan with quieter, more efficient model",
                "Install a quieter, more energy-efficient exhaust fan to improve ventilation.", "electrical.png");
        task12 = taskRepository.save(task12);

        Task task13 = new Task(renovation, "Install new baseboards",
                "Install new baseboards around the perimeter of the bathroom to complete the updated look.", "carpentry.png");
        task13 = taskRepository.save(task13);

        Task task14 = new Task(renovation, "Install luxury towel warmer",
                "Install an electric towel warmer for added comfort and luxury after showering.", "electrical.png");
        task14 = taskRepository.save(task14);

        Task task15 = new Task(renovation, "Upgrade to a smart toilet",
                "Install a smart toilet with modern features such as bidet functions and heated seating.", "plumbing.png");
        task15 = taskRepository.save(task15);

        Task task16 = new Task(renovation, "Replace all faucets with high-end models",
                "Replace all faucets with luxury, water-efficient models to complete the modern design.", "plumbing.png");
        task16 = taskRepository.save(task16);

        Task task17 = new Task(renovation, "Add decorative tiling on shower walls",
                "Install decorative tiling, such as subway tiles or mosaic accents, on the shower walls.", "demolition.png");
        task17 = taskRepository.save(task17);

        Task task18 = new Task(renovation, "Install a heated towel rack",
                "Install a wall-mounted heated towel rack for added luxury and convenience.", "electrical.png");
        task18 = taskRepository.save(task18);

        Task task19 = new Task(renovation, "Install new window with frosted glass for privacy",
                "Replace the old window with a new frosted glass window for privacy while allowing natural light.", "window.png");
        task19 = taskRepository.save(task19);

        Task task20 = new Task(renovation, "Paint walls with waterproof bathroom paint",
                "Paint the bathroom walls with a special waterproof paint to prevent mold and mildew.", "house.png");
        task20 = taskRepository.save(task20);

        // Add tasks to the renovation and rooms
        task1.getRooms().add(bathroom);
        task2.getRooms().add(bathroom);
        task3.getRooms().add(bathroom);
        task4.getRooms().add(bathroom);
        task5.getRooms().add(bathroom);
        task6.getRooms().add(bathroom);
        task7.getRooms().add(bathroom);
        task8.getRooms().add(bathroom);
        task9.getRooms().add(bathroom);
        task10.getRooms().add(bathroom);
        task11.getRooms().add(bathroom);
        task12.getRooms().add(bathroom);
        task13.getRooms().add(bathroom);
        task14.getRooms().add(bathroom);
        task15.getRooms().add(bathroom);
        task16.getRooms().add(bathroom);
        task17.getRooms().add(bathroom);
        task18.getRooms().add(bathroom);
        task19.getRooms().add(bathroom);
        task20.getRooms().add(bathroom);

        renovation.addTask(task1);
        renovation.addTask(task2);
        renovation.addTask(task3);
        renovation.addTask(task4);
        renovation.addTask(task5);
        renovation.addTask(task6);
        renovation.addTask(task7);
        renovation.addTask(task8);
        renovation.addTask(task9);
        renovation.addTask(task10);
        renovation.addTask(task11);
        renovation.addTask(task12);
        renovation.addTask(task13);
        renovation.addTask(task14);
        renovation.addTask(task15);
        renovation.addTask(task16);
        renovation.addTask(task17);
        renovation.addTask(task18);
        renovation.addTask(task19);
        renovation.addTask(task20);

        renovationRepository.save(renovation);
    }

}
