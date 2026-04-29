package org.ecm.services.integration.route;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import javax.activation.DataHandler;

import org.apache.camel.Exchange;
import org.apache.commons.io.IOUtils;
import org.apache.cxf.attachment.ByteDataSource;
import org.ecm.addons.converters.MediaConverter;
import org.ecm.addons.converters.MediaConverter.AudioFormat;
import org.ecm.addons.converters.exception.ConversionException;
import org.ecm.services.core.bean.Document;

public class ConversionServiceTransform {

	private MediaConverter mediaConverter;

	public MediaConverter getMediaConverter() {
		return mediaConverter;
	}

	public void setMediaConverter(MediaConverter mediaConverter) {
		this.mediaConverter = mediaConverter;
	}

	public void audioConversion(Exchange exchange) throws Exception {

		Document document = exchange.getIn().getBody(Document.class);

		if (document.getContentData() == null || document.getName()==null || "".equals(document.getName()))
			throw new ConversionException(
					"El contenido del documento a convertir o su nombre están vacíos");
		
		File tempSourceFile = createTempFile(document.getName());
		File tempTargetFile = createTempFile(document.getName() + "_CONVERTED");
		AudioFormat audioFormat = getAudioFormat((String) exchange.getIn()
				.getHeader("format"));

		//Copia del contenido original al fichero de entrada temporal 
		FileOutputStream fos = new FileOutputStream(tempSourceFile);
		IOUtils.copy(document.getContentData().getInputStream(), fos);

		//Conversión de audio con parametros por defecto
		mediaConverter.audioConversion(tempSourceFile.getPath(),
				tempTargetFile.getPath(), audioFormat);

		//Se modifica el nombre del documento de entrada sustituyendo la extensión
		document.setName(document.getName().replaceFirst("\\.[^.]*$",
				"."+audioFormat.getName()));
		
		dispatchContent(tempTargetFile, document, exchange,audioFormat);
	}

	/**
	 * Realiza el dispatch del documento añadiendole el nuevo contenido
	 * transformado
	 * 
	 * @param tempTargetFile
	 *            Fichero temporal con el documento transformado
	 * @param document
	 *            El documento a transformar
	 * @param exchange
	 *            {@link Exchange}
	 *            
	 * @param audioFormat
	 *            {@link AudioFormat}            
	 * @throws Exception
	 */
	private void dispatchContent(File tempTargetFile, Document document,
			Exchange exchange,AudioFormat audioFormat) throws Exception {

		// Se establece el contenido y se devuelve el mensaje
		ByteDataSource bds = new ByteDataSource(
				IOUtils.toByteArray(new FileInputStream(tempTargetFile)),
				audioFormat.getMime());
		bds.setName(document.getName());

		DataHandler dh = new DataHandler(bds);
		document.setContentData(dh);

		exchange.getOut().setBody(document);

	}

	/**
	 * Crea un fichero temporal con un timestamp
	 * 
	 * @param fileName
	 * @return
	 * @throws IOException
	 */
	private File createTempFile(String fileName) throws IOException {
		return File.createTempFile(fileName, null);
	}

	/**
	 * Obtiene el elemento de la enumeración adecuado en función del tipo de
	 * formato
	 * 
	 * @param type
	 *            tipo de formato
	 * @return {@link AudioFormat}
	 * @throws ConversionException
	 *             Cuando el tipo de formato no es compatible
	 */
	private AudioFormat getAudioFormat(String type) throws ConversionException {
		for (AudioFormat audioFormat : AudioFormat.values())
			if (audioFormat.getName().equals(type))
				return audioFormat;

		throw new ConversionException(
				"No es posible convertir el fichero al formato " + type
						+ " especificado");
	}
}
