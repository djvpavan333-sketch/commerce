package com.project.commerce.service;

import com.project.commerce.exceptions.APIException;
import com.project.commerce.exceptions.ResourceNotFoundException;
import com.project.commerce.model.Category;
import com.project.commerce.model.Product;
import com.project.commerce.payload.ProductDTO;
import com.project.commerce.payload.ProductResponse;
import com.project.commerce.repositories.CategoryRepository;
import com.project.commerce.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImplementation implements ProductService {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private FileService fileService;
    @Value("${project.image}")
    private String path;

    @Override
    public ProductDTO createProduct(ProductDTO productDTO, Long categoryId) {
        Product productExists=productRepository.findByProductName(productDTO.getProductName());
        if(productExists!=null)
            throw new APIException("Product with "+productDTO.getProductName()+" arleady exists");
        Category category=categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
        Product product=modelMapper.map(productDTO,Product.class);
        product.setImage("default.png");
        Double specialPrice= product.getPrice()-((product.getPrice()/100)*product.getDiscount());
        product.setSpecialPrice(specialPrice);
        product.setCategory(category);
        Product newProduct=productRepository.save(product);
        return modelMapper.map(newProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sortByAndOrder=sortBy.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetails= PageRequest.of(pageNumber,pageSize, sortByAndOrder);
        Page<Product> productPage=productRepository.findAll(pageDetails);
        List<Product> products=productPage.getContent();
        if(products.isEmpty())
            throw new APIException("There are no Product in the Database");
        List<ProductDTO> productDTOS=products.stream().
                map(product -> modelMapper.map(product, ProductDTO.class)).toList();
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getAllProductsByCategoryId(Long categoryId) {
        Category category=categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
        List<Product> products=productRepository.findByCategoryOrderByPriceAsc(category);
        List<ProductDTO> productDTOS=products.stream().
                map(product -> modelMapper.map(product, ProductDTO.class)).toList();
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTOS);
        return productResponse;
    }

    @Override
    public ProductResponse getProductsByKeyword(String keyword) {
        List<Product> products=productRepository.findByProductNameContainingIgnoreCase(keyword);
        if(products.isEmpty())
            throw new APIException("There are no Product with "+keyword+" in the Database");
        List<ProductDTO> productDTOS=products.stream().
                map(product -> modelMapper.map(product, ProductDTO.class)).toList();
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTOS);
        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDTO, Long productId) {
        Product productExists=productRepository.findByProductName(productDTO.getProductName());
        if(productExists!=null)
            throw new APIException("Product with "+productDTO.getProductName()+" arleady exists");
        Product product=modelMapper.map(productDTO, Product.class);
        Product productFromDB=productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","ProductId",productId));
        productFromDB.setProductName(product.getProductName());
        productFromDB.setDescription(product.getDescription());
        productFromDB.setQuantity(product.getQuantity());
        productFromDB.setPrice(product.getPrice());
        productFromDB.setDiscount(product.getDiscount());
        Double specialPrice=product.getPrice()-((product.getPrice()/100)*product.getDiscount());
        productFromDB.setSpecialPrice(specialPrice);
        productRepository.save(productFromDB);
        return modelMapper.map(productFromDB, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product=productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","ProductId",productId));
        productRepository.delete(product);
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product productFromDB=productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","ProductId",productId));
        String fileName=fileService.uploadImage(path,image);
        productFromDB.setImage(fileName);
        Product updateProduct=productRepository.save(productFromDB);
        return modelMapper.map(updateProduct, ProductDTO.class);
    }


}
