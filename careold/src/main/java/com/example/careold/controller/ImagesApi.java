package com.example.careold.controller;



import com.example.careold.common.DefineData;
import com.example.careold.common.PhotoUtil;
import com.example.careold.common.ReturnCodeUtil;
import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.OutputStream;
import java.util.Map;

/**
 * 功能：人员请求接口
 *
 */
@RestController
@RequestMapping("/restful/image")
public class ImagesApi {

    private static final Logger LOG = LoggerFactory.getLogger(ImagesApi.class);
//    @Autowired
//    ConstantProperties properties;
    @Value("${local-path}")
    private String path;
    /**
     * 功能：文件保存接口

     */
    @RequestMapping("/saveImage")
    public ListOrderedMap saveImage(@RequestParam("file") MultipartFile file) {
        ListOrderedMap result=new ListOrderedMap();
        LOG.info("-------------------------------ImagesApi.java  start----------------------------------");
        Map<String,String> res = PhotoUtil.saveFile(file,path);//C:/me/files/git/lin/oldIot/src/assets/img/
        LOG.info("-------------------------------ImagesApi.java  end----------------------------------");//C:/me/files/git/lin/oldIot/static/img
        
        if (DefineData.PHOTO_SAVE_SUCCESS.equals(res.get(DefineData.ERROR_CODE))) {
            result.put(ReturnCodeUtil.returnCode, "1111");
            result.put("filename", file.getOriginalFilename());
        } else {
            result.put(ReturnCodeUtil.returnCode, "0000"); // Fail code
            result.put("msg", res.get(DefineData.ERROR_MESSAGE));
        }
        return result;
    }


        @RequestMapping(value="/download")
    public ResponseEntity<byte[]> download(HttpServletRequest request, HttpServletResponse response, @RequestParam("name") String filename) {
        try {
            LOG.info("Request to download image: " + filename);
            // 尝试直接使用文件名，如果需要转码再启用下面的代码
            // filename = new String(filename.getBytes("iso-8859-1"), "UTF-8");
            
            String path2 = path;
            File file = new File(path2 + filename);
            
            if (!file.exists()) {
                LOG.error("File not found: " + file.getAbsolutePath());
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            
            LOG.info("Serving file from: " + file.getAbsolutePath());
            
            HttpHeaders headers = new HttpHeaders();
            // 设置为 inline 以便在浏览器中直接显示
            headers.add("Content-Disposition", "inline; filename=\"" + filename + "\"");
            
            // 根据文件后缀设置 Content-Type
            String lowerName = filename.toLowerCase();
            if (lowerName.endsWith(".png")) {
                headers.setContentType(MediaType.IMAGE_PNG);
            } else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
                headers.setContentType(MediaType.IMAGE_JPEG);
            } else {
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            }
            
            return new ResponseEntity<>(FileUtils.readFileToByteArray(file), headers, HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error downloading image", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value="/downloadTwo")
    public static void loanPic(String picPath, HttpServletRequest request, HttpServletResponse response, @RequestParam("name") String filename){

        String path = request.getServletContext().getRealPath("/upload/");
        File file = new File(path + File.separator + filename);
        if(file==null || !file.exists()){
            return;
        }


        OutputStream os=null;
        try {
            response.reset();
            response.setContentType("application/octet-stream;charset=utf-8");
            response.setHeader("content-Disposition","attachment;filename="+file.getName() );
            os=response.getOutputStream();
            os.write(FileUtils.readFileToByteArray(file));
            os.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
