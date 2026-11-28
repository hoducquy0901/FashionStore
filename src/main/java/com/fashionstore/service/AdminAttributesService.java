package com.fashionstore.service;

import com.fashionstore.entity.Category;
import com.fashionstore.entity.Color;
import com.fashionstore.entity.Inventory;
import com.fashionstore.entity.Size;
import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.repository.ColorRepository;
import com.fashionstore.repository.InventoryRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.repository.ProductVariantRepository;
import com.fashionstore.repository.SizeRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAttributesService {
    private final InventoryRepository inventoryRepository;
    private final SizeRepository sizeRepository;
    private final ColorRepository colorRepository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;

    public AdminAttributesService(InventoryRepository inventoryRepository,
                                  SizeRepository sizeRepository,
                                  ColorRepository colorRepository,
                                  CategoryRepository categoryRepository,
                                  ProductVariantRepository variantRepository,
                                  ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.sizeRepository = sizeRepository;
        this.colorRepository = colorRepository;
        this.categoryRepository = categoryRepository;
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<String> inventoryLocations() {
        return inventoryRepository.findDistinctInventoryLocations();
    }

    @Transactional(readOnly = true)
    public List<Inventory> inventoryRows() {
        return inventoryRepository.findAllForAttributeManagement();
    }

    @Transactional(readOnly = true)
    public List<Size> sizes() {
        return sizeRepository.findAllByOrderBySizeNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Color> colors() {
        return colorRepository.findAllByOrderByColorNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categoryRepository.findAllByOrderByCategoryNameAsc();
    }

    @Transactional
    public void assignInventoryLocation(Integer inventoryId, String location) {
        String value = requiredText(location, "Vị trí kho", 50);
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dòng tồn kho"));
        inventory.setInventoryLocation(value);
        inventory.setUpdateAt(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void renameInventoryLocation(String oldLocation, String newLocation) {
        String oldValue = requiredText(oldLocation, "Vị trí kho", 50);
        String newValue = requiredText(newLocation, "Vị trí kho", 50);
        if (oldValue.equalsIgnoreCase(newValue)) return;
        List<Inventory> rows = inventoryRepository.findAllByInventoryLocationOrderByInventoryIdAsc(oldValue);
        if (rows.isEmpty()) throw new IllegalArgumentException("Không tìm thấy vị trí kho cần sửa");
        rows.forEach(row -> {
            row.setInventoryLocation(newValue);
            row.setUpdateAt(LocalDateTime.now());
        });
        inventoryRepository.saveAll(rows);
    }

    @Transactional
    public void removeInventoryLocation(String location, String moveTo) {
        String from = requiredText(location, "Vị trí kho", 50);
        String destination = requiredText(moveTo, "Vị trí nhận hàng", 50);
        if (from.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("Vị trí nhận hàng phải khác vị trí cần xóa");
        }
        List<Inventory> rows = inventoryRepository.findAllByInventoryLocationOrderByInventoryIdAsc(from);
        if (rows.isEmpty()) throw new IllegalArgumentException("Không tìm thấy vị trí kho cần xóa");
        rows.forEach(row -> {
            row.setInventoryLocation(destination);
            row.setUpdateAt(LocalDateTime.now());
        });
        inventoryRepository.saveAll(rows);
    }

    @Transactional
    public void saveSize(Integer id, String name) {
        String value = requiredText(name, "Kích cỡ", 20);
        ensureUniqueName(sizeRepository.findAllByOrderBySizeNameAsc().stream()
                .map(Size::getSizeName).toList(), value, id == null ? null : sizeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kích cỡ")).getSizeName());
        Size size = id == null ? new Size() : sizeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kích cỡ"));
        size.setSizeName(value);
        sizeRepository.save(size);
    }

    @Transactional
    public void deleteSize(Integer id) {
        Size size = sizeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kích cỡ"));
        if (variantRepository.existsBySize_SizeId(id)) {
            throw new IllegalArgumentException("Kích cỡ đang được biến thể sản phẩm sử dụng, không thể xóa");
        }
        sizeRepository.delete(size);
    }

    @Transactional
    public void saveColor(Integer id, String name, String hex) {
        String value = requiredText(name, "Màu sắc", 50);
        String colorHex = hex == null || hex.isBlank() ? null : hex.trim();
        if (colorHex != null && (!colorHex.matches("^#[0-9a-fA-F]{6}$") || colorHex.length() > 20)) {
            throw new IllegalArgumentException("Mã màu phải có dạng #RRGGBB");
        }
        String oldName = id == null ? null : colorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy màu sắc")).getColorName();
        ensureUniqueName(colorRepository.findAllByOrderByColorNameAsc().stream()
                .map(Color::getColorName).toList(), value, oldName);
        Color color = id == null ? new Color() : colorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy màu sắc"));
        color.setColorName(value);
        color.setColorHex(colorHex);
        colorRepository.save(color);
    }

    @Transactional
    public void deleteColor(Integer id) {
        Color color = colorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy màu sắc"));
        if (variantRepository.existsByColor_ColorId(id)) {
            throw new IllegalArgumentException("Màu sắc đang được biến thể sản phẩm sử dụng, không thể xóa");
        }
        colorRepository.delete(color);
    }

    @Transactional
    public void saveCategory(Integer id, Integer parentId, String name, String description, String status) {
        String value = requiredText(name, "Tên danh mục", 100);
        String detail = description == null ? "" : description.trim();
        if (detail.length() > 255) throw new IllegalArgumentException("Mô tả tối đa 255 ký tự");
        String safeStatus = status == null ? "ACTIVE" : status.trim().toUpperCase();
        if (!safeStatus.equals("ACTIVE") && !safeStatus.equals("INACTIVE")) {
            throw new IllegalArgumentException("Trạng thái danh mục không hợp lệ");
        }
        Category category = id == null ? new Category() : categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục"));
        if (id != null && id.equals(parentId)) throw new IllegalArgumentException("Danh mục không thể là danh mục cha của chính nó");
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Danh mục cha không tồn tại"));
            if (parent.getParentCategoryId() != null) {
                throw new IllegalArgumentException("Chỉ hỗ trợ danh mục gốc và danh mục con một cấp");
            }
            if (id != null && category.getParentCategoryId() == null
                    && categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                    .anyMatch(item -> id.equals(item.getParentCategoryId()))) {
                throw new IllegalArgumentException("Hãy chuyển danh mục con trước khi đổi danh mục gốc thành danh mục con");
            }
        }
        Integer targetParent = parentId;
        boolean duplicate = categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                .anyMatch(existing -> !existing.getCategoryId().equals(id)
                        && existing.getCategoryName().equalsIgnoreCase(value)
                        && java.util.Objects.equals(existing.getParentCategoryId(), targetParent));
        if (duplicate) throw new IllegalArgumentException("Tên danh mục đã tồn tại cùng cấp");
        category.setParentCategoryId(parentId);
        category.setCategoryName(value);
        category.setDescription(detail.isBlank() ? null : detail);
        category.setStatus(safeStatus);
        categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục"));
        if (productRepository.existsByCategoryId(id)) {
            throw new IllegalArgumentException("Danh mục đang được sản phẩm sử dụng, không thể xóa");
        }
        if (categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                .anyMatch(item -> id.equals(item.getParentCategoryId()))) {
            throw new IllegalArgumentException("Danh mục còn danh mục con, hãy chuyển hoặc xóa danh mục con trước");
        }
        categoryRepository.delete(category);
    }

    private String requiredText(String text, String label, int maxLength) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " không được để trống");
        if (value.length() > maxLength) throw new IllegalArgumentException(label + " tối đa " + maxLength + " ký tự");
        return value;
    }

    private void ensureUniqueName(List<String> names, String candidate, String currentName) {
        if (names.stream().anyMatch(name -> name.equalsIgnoreCase(candidate)
                && (currentName == null || !name.equalsIgnoreCase(currentName)))) {
            throw new IllegalArgumentException("Tên đã tồn tại");
        }
    }
}
