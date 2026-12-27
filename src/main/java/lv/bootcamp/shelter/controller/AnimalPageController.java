package lv.bootcamp.shelter.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.form.AnimalForm;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;


@Controller
@RequiredArgsConstructor
public class AnimalPageController {

    private final AnimalService animalService;

    @GetMapping("/")
    public String home() {
        return "homePage";
    }

    @GetMapping("/animals")
    public String listAnimals(Model model) {
        model.addAttribute("animals", animalService.findAll());
        return "animals/list";
    }

    @GetMapping("/animals/new")
    public String newAnimalForm(Model model) {
        model.addAttribute("animalForm", new AnimalForm(null, null, null, null, null, null));
        model.addAttribute("animalTypes", AnimalType.values());
        return "animals/form";
    }

    @PostMapping("/animals")
    public String createAnimal(
            Model model,
            @Valid @ModelAttribute("animalForm") AnimalForm animalForm,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("animalTypes", AnimalType.values());
            return "animals/form";
        }

        AnimalCreateRequest request = new AnimalCreateRequest(
                animalForm.name(),
                animalForm.type(),
                animalForm.breed(),
                animalForm.age(),
                animalForm.description(),
                animalForm.imageUrl()
        );

        animalService.create(request);

        return "redirect:/animals";
    }
}
